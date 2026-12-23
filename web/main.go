package main

import (
	"context"
	"io/fs"
	"log"
	"net/http"
	"os"
	"time"

	"Potpissers-web/db"

	"github.com/jackc/pgx/v5/pgxpool"
)

const minecraftUsernameLookupUrl = "https://api.minecraftservices.com/minecraft/profile/lookup/name/"
const potpissersRedditApiUrl = "https://oauth.reddit.com/r/potpissers/new.json?limit=100"

var postgresPool = func() *pgxpool.Pool {
	pool, err := pgxpool.New(context.Background(), os.Getenv("POSTGRES_CONNECTION_STRING"))
	handleFatalErr(err)
	// defer'd => main
	return pool
}()

var queries = db.New(postgresPool)

func main() {
	defer postgresPool.Close()
	println("init done")

	timeout, cancel := context.WithTimeout(context.Background(), 15*time.Second)
	defer cancel()
	done := make(chan struct{})

	go func() {

		doApi()
		println("main api done")

		pagesMu.Lock()
		renderPages()
		pagesMu.Unlock()
		println("templates done")

		for endpoint, bytes := range map[string]*[]byte{
			"/":    &home,
			"/hub": &home,
			"/mz":  &mz,
			"/hcf": &hcf,
		} {
			pointer := bytes
			http.HandleFunc(endpoint, func(w http.ResponseWriter, r *http.Request) {
				w.Header().Set("Content-Security-Policy", "frame-ancestors *")
				pagesMu.RLock()
				page := *pointer
				pagesMu.RUnlock()
				if _, err := w.Write(page); err != nil {
					log.Println(err) // the visitor left
				}

				handleRedditPostDataUpdate()
				handleDiscordMessagesUpdate(discordGeneralChan, discordGeneralChannelId, &mostRecentDiscordGeneralMessageId, &discordMessages, "general")
				handleDiscordMessagesUpdate(discordChangelogChan, discordChangelogChannelId, &mostRecentDiscordChangelogMessageId, &changelog, "changelog")
				handleDiscordMessagesUpdate(discordAnnouncementsChan, discordAnnouncementsChannelId, &mostRecentDiscordAnnouncementsMessageId, &announcements, "announcements")
			})
			println(endpoint + " done")
		}

		http.HandleFunc("/github", func(w http.ResponseWriter, r *http.Request) {
			http.Redirect(w, r, "https://github.com/potpissers", http.StatusMovedPermanently)
		})
		http.HandleFunc("/reddit", func(w http.ResponseWriter, r *http.Request) {
			http.Redirect(w, r, "https://www.reddit.com/r/potpissers/", http.StatusMovedPermanently)
		})
		http.HandleFunc("/discord", func(w http.ResponseWriter, r *http.Request) {
			http.Redirect(w, r, "https://discord.gg/Cqnvktf7EF", http.StatusFound)
		})

		frontend, err := fs.Sub(frontendFiles, "frontend")
		handleFatalErr(err)
		for _, fileName := range []string{"/static.css", "/static.js", "/static-donate.js", "/static-init.js", "/potpisser.jpg", "/favicon.png"} {
			http.Handle(fileName, http.FileServerFS(frontend))
		}

		mzMapDir := os.Getenv("MZ_MAP_DIR")
		if mzMapDir == "" {
			mzMapDir = "frontend/mz-map"
		}
		http.Handle("/mz-map/", http.StripPrefix("/mz-map", http.FileServer(http.Dir(mzMapDir))))

		close(done)
	}()

	select {
	case <-timeout.Done():
		os.Exit(1)
	case <-done:
		address := os.Getenv("WEB_ADDRESS")
		if address == "" {
			address = "127.0.0.1:8080"
		}
		println("starting server on", address)
		certificate, key := os.Getenv("TLS_CERT_FILE"), os.Getenv("TLS_KEY_FILE")
		for { // TODO fix whatever the fuck is causing EOF error
			var err error
			if certificate == "" {
				err = http.ListenAndServe(address, nil)
			} else {
				err = http.ListenAndServeTLS(address, certificate, key, nil)
			}
			if err != nil {
				log.Println(err)
			}
		}
	}
}
