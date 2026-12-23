// The website demo: a fresh local Supabase and the website, both gone again when this closes.
//
//	demo.exe [-no-browser] [backup.sql]
//
// Based on scripts/db.mjs of https://github.com/memeasaur/Untitled-moviesite.
package main

import (
	"bufio"
	"crypto/tls"
	"errors"
	"flag"
	"fmt"
	"net"
	"net/http"
	"os"
	"os/exec"
	"os/signal"
	"path/filepath"
	"regexp"
	"strings"
	"syscall"
	"time"
	"unsafe"

	"golang.org/x/sys/windows"
)

const (
	lockAddress = "127.0.0.1:56300"
	label       = "label=com.supabase.cli.project=potpissers" // project_id in supabase/config.toml
	database    = "postgresql://postgres:postgres@127.0.0.1:56322/postgres"
)

var (
	// Ctrl+C, Ctrl+Break, and closing the window (SIGTERM). Windows ends this process
	// about five seconds after a close, so the cleanup runs in a process of its own.
	interrupt      = make(chan os.Signal, 1)
	errInterrupted = errors.New("interrupted")

	supabase string // path of the CLI
)

func main() {
	signal.Notify(interrupt, os.Interrupt, syscall.SIGTERM)
	// A double-clicked program is alone in its console, which would close with the message unread.
	ownWindow := consoleProcesses() == 1

	err := demo()
	if err != nil {
		fmt.Println("\n" + err.Error())
	}
	if ownWindow {
		fmt.Println("\nPress Enter to close this window.")
		bufio.NewReader(os.Stdin).ReadString('\n')
	}
	if err != nil {
		os.Exit(1)
	}
}

// demo checks what it needs, runs the demo, and cleans up if it got as far as touching Supabase.
func demo() (err error) {
	noBrowser := flag.Bool("no-browser", false, "do not open the browser")
	flag.Parse()
	backup := flag.Arg(0)
	if backup != "" {
		if info, err := os.Stat(backup); err != nil || info.IsDir() {
			return fmt.Errorf("No such backup file: %s", backup)
		}
		if backup, err = filepath.Abs(backup); err != nil {
			return err
		}
	}
	root, err := repository()
	if err != nil {
		return err
	}
	if err := os.Chdir(root); err != nil {
		return err
	}

	if _, err := exec.LookPath("docker"); err != nil {
		return errors.New("Docker is missing. Install Docker Desktop: https://docs.docker.com/desktop/")
	}
	if detached("docker", "version").Run() != nil {
		return errors.New("Docker is not running. Start Docker Desktop and try again.")
	}
	if supabase, err = exec.LookPath("supabase"); err != nil {
		return errors.New("The Supabase CLI is missing: https://supabase.com/docs/guides/local-development/cli/getting-started")
	}
	goTool, err := exec.LookPath("go")
	if err != nil {
		goTool = filepath.Join(os.Getenv("USERPROFILE"), "sdk", "go", "bin", "go.exe")
		if _, err := os.Stat(goTool); err != nil {
			return errors.New("Go is missing. Install Go 1.24 or newer: https://go.dev/dl/")
		}
	}
	if backup != "" {
		if _, err := exec.LookPath("python"); err != nil {
			return errors.New("Loading a backup needs Python 3: https://www.python.org/downloads/")
		}
	}

	// Held while this runs, so that a second demo does not delete the first one's database.
	// Windows frees it however the process ends.
	lock, err := net.Listen("tcp", lockAddress)
	if err != nil {
		return fmt.Errorf("The demo is already open (or something else uses %s).", lockAddress)
	}
	defer lock.Close()

	settings, address, err := settings()
	if err != nil {
		return err
	}
	if connection, err := net.DialTimeout("tcp", address, time.Second); err == nil {
		connection.Close()
		return fmt.Errorf("%s is already in use. Is the website already running?", address)
	}

	defer func() {
		if errors.Is(err, errInterrupted) {
			err = nil // closing the demo is not a failure
		}
		err = errors.Join(err, cleanUp())
	}()

	if len(leftovers()) > 0 {
		fmt.Println("Deleting the containers and data left from an earlier run...")
		if err := run(exec.Command(supabase, "stop", "--no-backup")); err != nil {
			return failed("Could not delete what an earlier run left", err)
		}
	}
	fmt.Println("Starting a fresh database. It is deleted when the demo closes.")
	if err := run(exec.Command(supabase, "start")); err != nil {
		return failed("supabase start failed", err)
	}
	if backup != "" {
		load := exec.Command("python", filepath.Join("supabase", "load-backup.py"), backup, "--yes")
		load.Env = append(os.Environ(), "PYTHONUNBUFFERED=1")
		if err := run(load); err != nil {
			return failed("The backup was not loaded", err)
		}
	}

	fmt.Println("Building the website...")
	if err := run(exec.Command(goTool, "build", "-C", "web", "-o", "Potpissers-web.exe", ".")); err != nil {
		return failed("The website did not build", err)
	}
	return serve(settings, address, *noBrowser)
}

// serve runs the website until it exits or the demo is interrupted.
func serve(settings []string, address string, noBrowser bool) error {
	// It runs from web/, where the optional frontend/mz-map folder is.
	program, err := filepath.Abs(filepath.Join("web", "Potpissers-web.exe"))
	if err != nil {
		return err
	}
	website := exec.Command(program)
	website.Dir = "web"
	website.Env = append(os.Environ(), settings...)
	exited, job, err := start(website)
	if err != nil {
		return failed("The website did not start", err)
	}
	defer func() {
		windows.CloseHandle(job) // ends the website
		<-exited
	}()

	url := "http://" + address
	if lookup(settings, "TLS_CERT_FILE") != "" {
		url = "https://" + address
	}
	client := &http.Client{Timeout: 2 * time.Second, Transport: &http.Transport{
		// Only asks whether the local website answers; its certificate is for its public name.
		TLSClientConfig: &tls.Config{InsecureSkipVerify: true},
	}}
	deadline := time.After(30 * time.Second)
	for answered := false; !answered; {
		select {
		case <-interrupt:
			return errInterrupted
		case err := <-exited:
			exited <- err
			return websiteExit(err)
		case <-deadline:
			return errors.New("The website did not answer within 30 seconds.")
		case <-time.After(300 * time.Millisecond):
			if response, err := client.Get(url); err == nil {
				response.Body.Close()
				answered = true
			}
		}
	}

	fmt.Printf("\nWebsite: %s\nPress Ctrl+C or close this window to stop it and delete the database.\n\n", url)
	if !noBrowser {
		if err := detached("rundll32", "url.dll,FileProtocolHandler", url).Start(); err != nil {
			fmt.Println("Could not open the browser:", err)
		}
	}
	select {
	case <-interrupt:
		return errInterrupted
	case err := <-exited:
		exited <- err
		return websiteExit(err)
	}
}

// websiteExit tells a website that stopped by itself from one that Ctrl+C reached first.
func websiteExit(err error) error {
	select {
	case <-interrupt:
		return errInterrupted
	case <-time.After(500 * time.Millisecond):
		return fmt.Errorf("The website stopped by itself (%v), see above.", err)
	}
}

// cleanUp deletes the Supabase stack and its data, and checks that nothing is left.
func cleanUp() error {
	fmt.Println("\nStopping: deleting the Supabase containers and data. This takes a moment...")
	// Detached, so that another Ctrl+C or the closing window does not reach it. It writes to a file,
	// because a pipe to this process would break if Windows ends it first.
	logPath := filepath.Join(os.TempDir(), "potpissers-demo-stop.log")
	log, err := os.Create(logPath)
	if err != nil {
		return err
	}
	defer log.Close()
	stop := detached(supabase, "stop", "--no-backup")
	stop.Stdout, stop.Stderr = log, log
	if err := stop.Start(); err != nil {
		return failed("Could not run supabase stop --no-backup", err)
	}
	stopped := make(chan error, 1)
	go func() { stopped <- stop.Wait() }()
	for {
		select {
		case <-interrupt:
			fmt.Println("Still stopping, please wait. If this is cut off, run: supabase stop --no-backup")
		case err := <-stopped:
			left := leftovers()
			if err == nil && len(left) == 0 {
				fmt.Println("Stopped. Nothing is left.")
				return nil
			}
			output, _ := os.ReadFile(logPath)
			return fmt.Errorf("%s\nNOT everything was deleted (%v). Left: %s\nRun: supabase stop --no-backup",
				output, err, strings.Join(left, ", "))
		}
	}
}

// leftovers names what Docker still holds of this project.
func leftovers() (left []string) {
	for _, list := range [][]string{
		{"ps", "-a", "--format", "container {{.Names}}"},
		{"volume", "ls", "--format", "volume {{.Name}}"},
		{"network", "ls", "--format", "network {{.Name}}"},
	} {
		output, err := detached("docker", append(list, "--filter", label)...).Output()
		if err != nil {
			return append(left, "unknown, Docker did not answer")
		}
		for _, line := range strings.Split(strings.TrimSpace(string(output)), "\n") {
			if line != "" {
				left = append(left, line)
			}
		}
	}
	return left
}

// detached is a command in a hidden console of its own, out of reach of Ctrl+C here.
func detached(name string, args ...string) *exec.Cmd {
	command := exec.Command(name, args...)
	command.SysProcAttr = &syscall.SysProcAttr{CreationFlags: windows.CREATE_NO_WINDOW}
	return command
}

// start starts a command in a job object of its own. Windows ends everything in the job when its
// handle is closed, which also happens if this process is killed.
func start(command *exec.Cmd) (chan error, windows.Handle, error) {
	if command.Stdout == nil {
		command.Stdout, command.Stderr = os.Stdout, os.Stderr
	}
	job, err := windows.CreateJobObject(nil, nil)
	if err != nil {
		return nil, 0, err
	}
	limits := windows.JOBOBJECT_EXTENDED_LIMIT_INFORMATION{}
	limits.BasicLimitInformation.LimitFlags = windows.JOB_OBJECT_LIMIT_KILL_ON_JOB_CLOSE
	if _, err := windows.SetInformationJobObject(job, windows.JobObjectExtendedLimitInformation,
		uintptr(unsafe.Pointer(&limits)), uint32(unsafe.Sizeof(limits))); err != nil {
		return nil, 0, err
	}
	if err := command.Start(); err != nil {
		return nil, 0, err
	}
	process, err := windows.OpenProcess(windows.PROCESS_SET_QUOTA|windows.PROCESS_TERMINATE, false, uint32(command.Process.Pid))
	if err == nil {
		err = windows.AssignProcessToJobObject(job, process)
		windows.CloseHandle(process)
	}
	if err != nil {
		command.Process.Kill()
		return nil, 0, err
	}
	exited := make(chan error, 1)
	go func() { exited <- command.Wait() }()
	return exited, job, nil
}

// run runs a command to its end, or ends it and returns errInterrupted.
func run(command *exec.Cmd) error {
	exited, job, err := start(command)
	if err != nil {
		return err
	}
	defer windows.CloseHandle(job)
	select {
	case err = <-exited:
		if err == nil {
			return nil
		}
		// Ctrl+C reaches the command too, and it can exit before the signal has arrived here.
		select {
		case <-interrupt:
			return errInterrupted
		case <-time.After(500 * time.Millisecond):
			return err
		}
	case <-interrupt:
		windows.TerminateJobObject(job, 1)
		<-exited
		return errInterrupted
	}
}

func failed(message string, err error) error {
	if errors.Is(err, errInterrupted) {
		return err
	}
	return fmt.Errorf("%s: %v", message, err)
}

// repository finds the repository around this program, or else around the working folder.
func repository() (string, error) {
	var from []string
	if executable, err := os.Executable(); err == nil {
		from = append(from, filepath.Dir(executable))
	}
	if folder, err := os.Getwd(); err == nil {
		from = append(from, folder)
	}
	for _, folder := range from {
		for {
			_, configError := os.Stat(filepath.Join(folder, "supabase", "config.toml"))
			_, websiteError := os.Stat(filepath.Join(folder, "web", "main.go"))
			if configError == nil && websiteError == nil {
				return folder, nil
			}
			parent := filepath.Dir(folder)
			if parent == folder {
				break
			}
			folder = parent
		}
	}
	return "", errors.New("Cannot find the Potpissers repository. Keep this program inside it.")
}

var settingLine = regexp.MustCompile(`^\s*([A-Za-z_]\w*)=(.*)$`)

// settings reads .env.local, or the example, and returns the variables and the website's local address.
func settings() (variables []string, address string, err error) {
	file := ".env.local"
	if _, err := os.Stat(file); err != nil {
		file = ".env.local.example"
	}
	contents, err := os.ReadFile(file)
	if err != nil {
		return nil, "", err
	}
	fmt.Println("Settings from", file)
	for _, line := range strings.Split(strings.TrimPrefix(string(contents), "\ufeff"), "\n") {
		if match := settingLine.FindStringSubmatch(line); match != nil {
			value := strings.TrimSpace(match[2])
			if len(value) >= 2 && strings.HasPrefix(value, `"`) && strings.HasSuffix(value, `"`) {
				value = value[1 : len(value)-1]
			}
			variables = append(variables, match[1]+"="+value)
		}
	}
	// The demo only ever shows its own database, whatever the file points to.
	variables = append(variables, "POSTGRES_CONNECTION_STRING="+database)

	listen := lookup(variables, "WEB_ADDRESS")
	if listen == "" {
		listen = "127.0.0.1:8080"
		variables = append(variables, "WEB_ADDRESS="+listen)
	}
	host, port, err := net.SplitHostPort(listen)
	if err != nil {
		return nil, "", fmt.Errorf("WEB_ADDRESS in %s: %v", file, err)
	}
	if host == "" || host == "0.0.0.0" {
		host = "127.0.0.1"
	}
	return variables, net.JoinHostPort(host, port), nil
}

// lookup returns a variable's value as the website will see it.
func lookup(variables []string, name string) string {
	value := os.Getenv(name)
	for _, variable := range variables {
		if rest, found := strings.CutPrefix(variable, name+"="); found {
			value = rest
		}
	}
	return value
}

func consoleProcesses() int {
	list := make([]uint32, 4)
	count, _, _ := windows.NewLazySystemDLL("kernel32.dll").NewProc("GetConsoleProcessList").
		Call(uintptr(unsafe.Pointer(&list[0])), uintptr(len(list)))
	return int(count)
}
