package main

import (
	"context"
	"time"

	"Potpissers-web/db"
)

type koth struct {
	ServerKothsId        int        `json:"server_koths_id"`
	StartTimestamp       time.Time  `json:"start_timestamp"`
	LootFactor           int        `json:"loot_factor"`
	MaxTimer             int        `json:"max_timer"`
	IsMovementRestricted bool       `json:"is_movement_restricted"`
	CappingUserUUID      *string    `json:"capping_user_uuid"`
	EndTimestamp         *time.Time `json:"end_timestamp"`
	CappingPartyUUID     *string    `json:"capping_party_uuid"`
	CapMessage           *string    `json:"cap_message"`
	World                string     `json:"world"`
	X                    int        `json:"x"`
	Y                    int        `json:"y"`
	Z                    int        `json:"z"`
	GameModeName         string     `json:"game_mode_name"`
	ServerName           string     `json:"server_name"`
	ArenaName            string     `json:"arena_name"`
	Creator              string     `json:"creator"`
}

var koths = func() []koth {
	rows, err := queries.GetNetworkKoths(context.Background())
	handleFatalErr(err)
	var koths = []koth{}
	for _, row := range rows {
		// The newest koths are finished ones, so these three must be set.
		required(row.CappingUserUuid, "koth capping_user_uuid")
		required(row.EndTimestamp, "koth end_timestamp")
		required(row.CapMessage, "koth cap_message")
		koths = append(koths, toKoth(db.GetServerKothsRow(row)))
	}
	return koths
}()

// toKoth leaves the capping player, end time and cap message empty for a koth that isn't finished.
func toKoth(row db.GetServerKothsRow) koth {
	return koth{
		ServerKothsId:        int(required(row.ServerKothsID, "koth server_koths_id")),
		StartTimestamp:       required(row.StartTimestamp, "koth start_timestamp"),
		LootFactor:           int(required(row.LootFactor, "koth loot_factor")),
		MaxTimer:             int(required(row.MaxTimer, "koth max_timer")),
		IsMovementRestricted: required(row.IsMovementRestricted, "koth is_movement_restricted"),
		CappingUserUUID:      row.CappingUserUuid,
		EndTimestamp:         row.EndTimestamp,
		CappingPartyUUID:     row.CappingPartyUuid,
		CapMessage:           row.CapMessage,
		World:                required(row.World, "koth world"),
		X:                    int(required(row.X, "koth x")),
		Y:                    int(required(row.Y, "koth y")),
		Z:                    int(required(row.Z, "koth z")),
		GameModeName:         required(row.GameModeName, "koth game_mode_name"),
		ServerName:           required(row.ServerName, "koth server_name"),
		ArenaName:            required(row.ArenaName, "koth arena_name"),
		Creator:              required(row.Creator, "koth creator"),
	}
}
