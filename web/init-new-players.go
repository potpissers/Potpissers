package main

import (
	"context"
	"encoding/json"
	"log"
	"net/http"
	"sync"
	"time"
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
	rows, err := queries.GetNewestPlayers(context.Background())
	handleFatalErr(err)
	for _, row := range rows {
		newPlayers = append(newPlayers, newPlayer{
			PlayerUuid: required(row.UserUuid, "new player user_uuid"),
			Referrer:   row.Referrer,
			Timestamp:  required(row.Timestamp, "new player timestamp"),
			RowNumber:  int(required(row.RowNumber, "new player row_number")),
		})
	}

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
