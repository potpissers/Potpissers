package main

import (
	"context"
	"encoding/json"
	"log"
	"net/http"
	"sync"
	"time"
)

func init() {
	connection, err := postgresPool.Acquire(context.Background())
	if err != nil {
		log.Fatal(err)
	}
	// defer'd -> below goroutine
	for _, channelName := range []string{"deaths", "drops", "chat", "koths", "referrals", "online", "offline", "server_data", "bandits", "factions"} {
		_, err = connection.Exec(context.Background(), "LISTEN "+channelName)
		if err != nil {
			connection.Release()
			log.Fatal(err)
		}
	}
	go func() {
		defer connection.Release()
		for {
			notification, err := connection.Conn().WaitForNotification(context.Background())
			if err != nil {
				log.Fatal(err)
			}
			switch notification.Channel { // TODO -> transitioning from ssr to csr like this absolutely can desync, oh well
			case "deaths":
				{
					var t death
					handleFatalErr(json.Unmarshal([]byte(notification.Payload), &t))
					jsonBytes, err := json.Marshal(sseMessage{"deaths", t})
					handleFatalErr(err)

					pagesMu.Lock()
					deaths = append([]death{t}, deaths...) // TODO -> this is necessary because html/css and go's templating can't handle reversing it for some reason. go's templater could maybe do it but it seems like more processing than this takes
					if data, isNew := getServerData(t.GameModeName, t.ServerName); !isNew {
						data.Deaths = append([]death{t}, data.Deaths...)
					}
					renderPages()
					pagesMu.Unlock()
					handleSseData(jsonBytes)
				}
			case "drops":
				{ // TODO
				}
			case "chat":
				{
					var t ingameMessage
					handleFatalErr(json.Unmarshal([]byte(notification.Payload), &t))
					jsonBytes, err := json.Marshal(sseMessage{"chat", t})
					handleFatalErr(err)

					pagesMu.Lock()
					messages = append([]ingameMessage{t}, messages...) // TODO -> this is necessary because html/css and go's templating can't handle reversing it for some reason. go's templater could maybe do it but it seems like more processing than this takes
					if data, isNew := getServerData(t.GameModeName, t.ServerName); !isNew {
						data.Messages = append([]ingameMessage{t}, data.Messages...)
					}
					renderPages()
					pagesMu.Unlock()
					handleSseData(jsonBytes)
				}
			case "koths":
				{
					var t koth
					handleFatalErr(json.Unmarshal([]byte(notification.Payload), &t))
					jsonBytes, err := json.Marshal(sseMessage{"koths", t})
					handleFatalErr(err)

					pagesMu.Lock()
					koths = append([]koth{t}, koths...) // TODO -> this is necessary because html/css and go's templating can't handle reversing it for some reason. go's templater could maybe do it but it seems like more processing than this takes
					if data, isNew := getServerData(t.GameModeName, t.ServerName); !isNew {
						data.Koths = append([]koth{t}, data.Koths...)
					}
					renderPages()
					pagesMu.Unlock()
					handleSseData(jsonBytes)
				}
			case "referrals":
				{
					var t newPlayer
					handleFatalErr(json.Unmarshal([]byte(notification.Payload), &t))
					jsonBytes, err := json.Marshal(sseMessage{"referrals", t})
					handleFatalErr(err)

					pagesMu.Lock()
					newPlayers = append([]newPlayer{t}, newPlayers...)

					renderPages()
					pagesMu.Unlock()
					handleSseData(jsonBytes)
				}
			case "online":
				{
					var t onlinePlayer
					handleFatalErr(json.Unmarshal([]byte(notification.Payload), &t))
					jsonBytes, err := json.Marshal(sseMessage{"online", t})
					handleFatalErr(err)
					pagesMu.Lock()
					for i, currentPlayer := range networkPlayers {
						if t.Uuid == currentPlayer.Uuid {
							networkPlayers = append(networkPlayers[:i], networkPlayers[i+1:]...)
							break
						}
					}
					networkPlayers = append([]onlinePlayer{t}, networkPlayers...)
					renderPages()
					pagesMu.Unlock()
					handleSseData(jsonBytes)
				}
			case "offline":
				{
					var t onlinePlayer
					handleFatalErr(json.Unmarshal([]byte(notification.Payload), &t))
					jsonBytes, err := json.Marshal(sseMessage{"offline", t})
					handleFatalErr(err)

					pagesMu.Lock()
					for i, data := range networkPlayers {
						if data.Uuid == t.Uuid { // the other fields differ in form from the loaded ones
							networkPlayers = append(networkPlayers[:i], networkPlayers[i+1:]...)
							break
						}
					}

					renderPages()
					pagesMu.Unlock()
					handleSseData(jsonBytes)
				}
			case "server_data":
				{
				} // TODO
			case "bandits":
				{
				} //TODO
			case "factions":
				{ // TODO
				}
			default:
				log.Fatal("postgres listen err")
			}
		}
	}()

	http.HandleFunc("/api/sse/main", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "text/event-stream")
		w.Header().Set("Cache-Control", "no-cache")
		w.Header().Set("Connection", "keep-alive")

		flusher, ok := w.(http.Flusher)
		if !ok {
			return
		}
		ch := make(chan []byte, 64)
		sseMutex.Lock()
		sseConnections[ch] = struct{}{}
		sseMutex.Unlock()
		defer func() {
			sseMutex.Lock()
			delete(sseConnections, ch)
			sseMutex.Unlock()
		}()
		flusher.Flush()

		// A comment line now and then keeps proxies from closing a quiet connection.
		heartbeat := time.NewTicker(30 * time.Second)
		defer heartbeat.Stop()
		controller := http.NewResponseController(w)
		for {
			var msg []byte
			select {
			case data, open := <-ch:
				if !open {
					return // too far behind; the browser reloads the page
				}
				msg = data
			case <-heartbeat.C:
				msg = []byte(": heartbeat\n\n")
			case <-r.Context().Done():
				return
			}
			if err := controller.SetWriteDeadline(time.Now().Add(10 * time.Second)); err != nil {
				log.Println(err)
			}
			if _, err := w.Write(msg); err != nil {
				return
			}
			flusher.Flush()
		}
	})
	println("sse init done")
}

var sseMutex sync.Mutex
var sseConnections = make(map[chan []byte]struct{})

type sseMessage struct {
	Type string `json:"type"`
	Data any    `json:"data"`
}

// handleSseData never waits for a visitor: one whose buffer is full is dropped.
func handleSseData(bytes []byte) {
	msg := []byte("data: " + string(bytes) + "\n\n")
	sseMutex.Lock()
	defer sseMutex.Unlock()
	for ch := range sseConnections {
		select {
		case ch <- msg:
		default:
			delete(sseConnections, ch)
			close(ch)
		}
	}
}
