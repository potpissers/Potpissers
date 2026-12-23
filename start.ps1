# Starts the local database and the website. Run it through start.cmd.
# Without a backup file it never wipes or resets the database.
param([string]$Backup)

function Stop-WithMessage($message) {
    Write-Host $message -ForegroundColor Red
    exit 1
}

if ($Backup) {
    if (-not (Test-Path -LiteralPath $Backup -PathType Leaf)) { Stop-WithMessage "No such backup file: $Backup" }
    $Backup = (Resolve-Path -LiteralPath $Backup).Path
}
Set-Location -LiteralPath $PSScriptRoot

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Stop-WithMessage "Docker is missing. Install Docker Desktop: https://docs.docker.com/desktop/"
}
cmd /c "docker info >nul 2>&1"
if ($LASTEXITCODE -ne 0) { Stop-WithMessage "Docker is not running. Start Docker Desktop and try again." }
if (-not (Get-Command supabase -ErrorAction SilentlyContinue)) {
    Stop-WithMessage "The Supabase CLI is missing: https://supabase.com/docs/guides/local-development/cli/getting-started"
}
$go = (Get-Command go -ErrorAction SilentlyContinue).Source
if (-not $go) { $go = Join-Path $env:USERPROFILE "sdk\go\bin\go.exe" }
if (-not (Test-Path -LiteralPath $go)) { Stop-WithMessage "Go is missing. Install Go 1.24 or newer: https://go.dev/dl/" }
if ($Backup -and -not (Get-Command python -ErrorAction SilentlyContinue)) {
    Stop-WithMessage "Loading a backup needs Python 3: https://www.python.org/downloads/"
}

$envFile = ".env.local"
if (-not (Test-Path $envFile)) { $envFile = ".env.local.example" }
Write-Host "Settings from $envFile"
foreach ($line in Get-Content $envFile) {
    if ($line -match '^\s*([A-Za-z_]\w*)=(.*)$') {
        $name = $Matches[1]
        $value = $Matches[2].Trim() -replace '^"(.*)"$', '$1'
        Set-Item -Path "Env:$name" -Value $value
    }
}

$address = $env:WEB_ADDRESS
if (-not $address) { $address = "127.0.0.1:8080" }
$port = [int]($address -replace '^.*:', '')
if (Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue) {
    Stop-WithMessage "Port $port is already in use. Is the website already running?"
}

$running = cmd /c "docker inspect -f {{.State.Running}} supabase_db_potpissers 2>nul"
if ($running -ne "true") {
    Write-Host "Starting the database..."
    supabase start
    if ($LASTEXITCODE -ne 0) { Stop-WithMessage "supabase start failed." }
}

if ($Backup) {
    python supabase/load-backup.py $Backup
    if ($LASTEXITCODE -ne 0) { Stop-WithMessage "The backup was not loaded." }
}

Write-Host "Building the website..."
& $go build -C web -o Potpissers-web.exe .
if ($LASTEXITCODE -ne 0) { Stop-WithMessage "The website did not build." }

$scheme = "http"
if ($env:TLS_CERT_FILE) { $scheme = "https" }
$shown = $address -replace '^(0\.0\.0\.0)?:', '127.0.0.1:'
Write-Host "`nWebsite: ${scheme}://$shown  (Ctrl+C stops it)`n" -ForegroundColor Green

# It runs from web/, where the optional frontend/mz-map folder is.
Set-Location web
.\Potpissers-web.exe
exit $LASTEXITCODE
