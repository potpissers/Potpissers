package main

import (
	"context"
	"time"

	"Potpissers-web/db"
)

type death struct {
	GameModeName      string    `json:"game_mode_name"`
	ServerName        string    `json:"server_name"`
	VictimUserFightId *int32    `json:"victim_user_fight_id"`
	Timestamp         time.Time `json:"timestamp"`
	VictimUuid        string    `json:"victim_uuid"`
	// TODO victim inventory
	DeathWorldName string  `json:"death_world_name"`
	DeathX         int     `json:"death_x"`
	DeathY         int     `json:"death_y"`
	DeathZ         int     `json:"death_z"`
	DeathMessage   string  `json:"death_message"`
	KillerUuid     *string `json:"killer_uuid"`
	// TODO killer weapon
	// TODO killer inventory
}

var deaths = func() []death {
	rows, err := queries.GetNetworkDeaths(context.Background())
	handleFatalErr(err)
	return toDeaths(rows)
}()

func toDeaths(rows []db.GetNetworkDeathsRow) []death {
	var deaths = []death{}
	for _, row := range rows {
		deaths = append(deaths, death{
			GameModeName:      required(row.GameModeName, "death game_mode_name"),
			ServerName:        required(row.Name, "death server name"),
			VictimUserFightId: row.VictimUserFightID,
			Timestamp:         required(row.Timestamp, "death timestamp"),
			VictimUuid:        required(row.VictimUuid, "death victim_uuid"),
			DeathWorldName:    required(row.DeathWorld, "death death_world"),
			DeathX:            int(required(row.DeathX, "death death_x")),
			DeathY:            int(required(row.DeathY, "death death_y")),
			DeathZ:            int(required(row.DeathZ, "death death_z")),
			DeathMessage:      required(row.DeathMessage, "death death_message"),
			KillerUuid:        row.KillerUuid,
		})
	}
	return deaths
}
