# Website design

Decisions about how the website runs. It is not online yet.

## One program

- One Go program with the templates, CSS, JavaScript and images inside it.
- Settings, secrets, certificates and the generated MineZ map stay outside it.
- One copy runs on one always-on host (a VPS, Fly.io, Railway or similar).

## Not serverless

It keeps data and rendered pages in memory, holds a database connection that listens for changes, and visitors stay
connected to it for live updates.

## Live updates

Server-sent events (SSE), not WebSockets, because updates only go from the server to the browser. Not Supabase
Realtime: Go already does the job, and browsers never touch the database service.

A visitor who falls too far behind is disconnected, and the browser reloads the page. A comment is sent every 30
seconds so that proxies keep quiet connections open.

## Why Go

It is written and working. Speed is not the reason. Java was considered so that the whole project would use one
language. Reconsider only if the site gets heavy development.

## Going online

Put Cloudflare in front for the static files, HTTPS and hiding the origin server. It passes SSE through, but it
cannot share one stream between visitors.

## If traffic ever became huge

Not needed now. Replace SSE with a small public JSON response, cached by the CDN for a second or two and polled by
browsers. Group or sample messages, rebuild pages on a timer, and run at least two copies.
