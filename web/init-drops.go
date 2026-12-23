package main

import (
	"context"
	"time"

	"Potpissers-web/db"
)

type supplyDrop struct {
	Id             int       `json:"id"`
	ServerName     string    `json:"server_name"`
	GameModeName   string    `json:"game_mode_name"`
	StartTimestamp time.Time `json:"start_timestamp"`

	NullableServerKothId     *int32    `json:"nullable_server_koth_id"`
	IsKothMovementRestricted bool      `json:"is_koth_movement_restricted"`
	WorldName                string    `json:"world_name"`
	X                        int       `json:"x"`
	Y                        int       `json:"y"`
	Z                        int       `json:"z"`
	Radius                   int       `json:"radius"`
	ChestOpenTimestamp       time.Time `json:"chest_open_timestamp"`
	LootFactor               int       `json:"loot_factor"`
	RestockTimer             int       `json:"restock_timer"`
	RestockAmount            int       `json:"restock_amount"`

	EndTimestamp time.Time `json:"end_timestamp"`
	WinMessage   string    `json:"win_message"`
}

var supplyDrops = func() []supplyDrop {
	rows, err := queries.GetNetworkSupplyDrops(context.Background())
	handleFatalErr(err)
	return toSupplyDrops(rows)
}()

func toSupplyDrops(rows []db.GetNetworkSupplyDropsRow) []supplyDrop {
	var drops = []supplyDrop{}
	for _, row := range rows {
		drops = append(drops, supplyDrop{
			Id:                       int(required(row.ID, "supply drop id")),
			ServerName:               required(row.ServerName, "supply drop server_name"),
			GameModeName:             required(row.GameModeName, "supply drop game_mode_name"),
			StartTimestamp:           required(row.StartTimestamp, "supply drop start_timestamp"),
			NullableServerKothId:     row.NullableServerKothID,
			IsKothMovementRestricted: required(row.IsKothMovementRestricted, "supply drop is_koth_movement_restricted"),
			WorldName:                required(row.WorldName, "supply drop world_name"),
			X:                        int(required(row.X, "supply drop x")),
			Y:                        int(required(row.Y, "supply drop y")),
			Z:                        int(required(row.Z, "supply drop z")),
			Radius:                   int(required(row.Radius, "supply drop radius")),
			ChestOpenTimestamp:       required(row.ChestOpenTimestamp, "supply drop chest_open_timestamp"),
			LootFactor:               int(required(row.LootFactor, "supply drop loot_factor")),
			RestockTimer:             int(required(row.RestockTimer, "supply drop restock_timer")),
			RestockAmount:            int(required(row.RestockAmount, "supply drop restock_amount")),
			EndTimestamp:             required(row.EndTimestamp, "supply drop end_timestamp"),
			WinMessage:               required(row.WinMessage, "supply drop win_message"),
		})
	}
	return drops
}
