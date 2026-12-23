package main

import (
	"context"
	"time"

	"Potpissers-web/db"
)

type ingameMessage struct {
	Uuid         string    `json:"uuid"`
	Message      string    `json:"message"`
	GameModeName string    `json:"game_mode_name"`
	ServerName   string    `json:"server_name"`
	Timestamp    time.Time `json:"timestamp"`
}

var messages = func() []ingameMessage {
	rows, err := queries.GetNetworkMessages(context.Background())
	handleFatalErr(err)
	return toIngameMessages(rows)
}()

func toIngameMessages(rows []db.WebChatHistory) []ingameMessage {
	var messages = []ingameMessage{}
	for _, row := range rows {
		messages = append(messages, ingameMessage{
			Uuid:         required(row.UserUuid, "chat message user_uuid"),
			Message:      required(row.Message, "chat message message"),
			GameModeName: required(row.GameModeName, "chat message game_mode_name"),
			ServerName:   required(row.ServerName, "chat message server_name"),
			Timestamp:    required(row.Timestamp, "chat message timestamp"),
		})
	}
	return messages
}
