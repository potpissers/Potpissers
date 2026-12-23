package main

import (
	"context"
	"time"
)

type onlinePlayer struct {
	Uuid          string    `json:"uuid"`
	Name          string    `json:"name"`
	GameModeName  string    `json:"game_mode_name"`
	ServerName    string    `json:"server_name"`
	ActiveFaction *string   `json:"active_faction"`
	NetworkJoin   time.Time `json:"network_join"`
	ServerJoin    time.Time `json:"server_join"`
}

var networkPlayers = func() []onlinePlayer {
	var currentPlayers = []onlinePlayer{}
	rows, err := queries.GetOnlinePlayers(context.Background())
	handleFatalErr(err)
	for _, row := range rows {
		currentPlayers = append(currentPlayers, onlinePlayer{ // TODO sort names
			Uuid:          required(row.UserUuid, "online player user_uuid"),
			Name:          required(row.UserName, "online player user_name"),
			GameModeName:  required(row.GameModeName, "online player game_mode_name"),
			ServerName:    required(row.ServerName, "online player server_name"),
			ActiveFaction: row.FactionUuid,
			NetworkJoin:   required(row.NetworkJoin, "online player network_join"),
			ServerJoin:    required(row.ServerJoin, "online player server_join"),
		})
	}

	println("online players done")
	return currentPlayers
}()
