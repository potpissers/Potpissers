package main

import (
	"encoding/json"
	"log"
	"net/http"
	"sync"
	"time"

	"github.com/jackc/pgx/v5"
)

type newPlayer struct {
	PlayerUuid string    `json:"player_uuid"`
	Referrer   *string   `json:"referrer"`
	Timestamp  time.Time `json:"timestamp"`
	RowNumber  int       `json:"row_number"`

	PlayerName string `json:"player_name"`
}

var newPlayers = func() []newPlayer {
	var newPlayers = []newPlayer{}
	getRowsBlocking("SELECT * FROM get_10_newest_players()", func(rows pgx.Rows) {
		var death newPlayer
		handleFatalPgx(pgx.ForEachRow(rows, []any{&death.PlayerUuid, &death.Referrer, &death.Timestamp, &death.RowNumber}, func() error {
			newPlayers = append(newPlayers, death)
			return nil
		}))
	})

	var waitGroup sync.WaitGroup
	for i := range newPlayers {
		waitGroup.Add(1)
		go func() {
			defer waitGroup.Done()
			newPlayers[i].PlayerName = getMojangName(newPlayers[i].PlayerUuid)
		}()
	}
	waitGroup.Wait()

	println("new players done")
	return newPlayers
}()

var mojangNameClient = &http.Client{Timeout: 3 * time.Second}

// getMojangName returns the UUID itself if Mojang has no name for it (such as for a test player) or can't be reached.
func getMojangName(uuid string) string {
	resp, err := mojangNameClient.Get("https://api.minecraftservices.com/minecraft/profile/lookup/" + uuid)
	if err != nil {
		log.Println(err)
		return uuid
	}
	defer resp.Body.Close()
	var result struct {
		Name string `json:"name"`
	}
	if resp.StatusCode != http.StatusOK || json.NewDecoder(resp.Body).Decode(&result) != nil || result.Name == "" {
		return uuid
	}
	return result.Name
}
