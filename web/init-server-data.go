package main

import (
	"context"
	"strings"
	"time"

	"Potpissers-web/db"
)

type faction struct {
	Name                    string    `json:"name"`
	PartyUuid               string    `json:"party_uuid"`
	FrozenUntil             time.Time `json:"frozen_until"`
	CurrentMaxDtr           float32   `json:"current_max_dtr"`
	CurrentRegenAdjustedDtr float32   `json:"current_regen_adjusted_dtr"`
}
type bandit struct {
	UserUuid            string    `json:"user_uuid"`
	DeathId             int       `json:"death_id"`
	DeathTimestamp      time.Time `json:"death_timestamp"`
	ExpirationTimestamp time.Time `json:"expiration_timestamp"`
	BanditMessage       string    `json:"bandit_message"`
}
type serverData struct {
	DeathBanMinutes               int       `json:"death_ban_minutes"`
	WorldBorderRadius             int       `json:"world_border_radius"`
	DefaultKothLootFactor         int       `json:"default_koth_loot_factor"`
	SharpnessLimit                int       `json:"sharpness_limit"`
	PowerLimit                    int       `json:"power_limit"`
	ProtectionLimit               int       `json:"protection_limit"`
	RegenLimit                    int       `json:"regen_limit"`
	StrengthLimit                 int       `json:"strength_limit"`
	IsWeaknessEnabled             bool      `json:"is_weakness_enabled"`
	IsBardPassiveDebuffingEnabled bool      `json:"is_bard_passive_debuffing_enabled"`
	DtrFreezeTimer                int       `json:"dtr_freeze_timer"`
	DtrMax                        float32   `json:"dtr_max"`
	OffPeakLivesNeeded            float32   `json:"off_peak_lives_needed"`
	Timestamp                     time.Time `json:"timestamp"`
	ServerName                    string    `json:"server_name"`
	GameModeName                  string    `json:"game_mode_name"`
	AttackSpeedName               string    `json:"attack_speed_name"`
	IsInitiallyWhitelisted        bool      `json:"is_initially_whitelisted"`

	Deaths      []death // TODO -> just put all of these in global slices
	Events      []abstractEvent
	Koths       []koth
	SupplyDrops []supplyDrop
	// Donations      []order TODO
	Messages []ingameMessage
	// Videos         []string TODO
	// TODO -> line items

	Factions []faction
	Bandits  []bandit
}

var currentHcfServerName string
var serverDatas = func() map[string]*serverData {
	serverDatas := queryServerDatas()
	updateCurrentHcfServerName(serverDatas)

	println("serverdatas done")
	return serverDatas
}()

func queryServerDatas() map[string]*serverData {
	serverDatas := make(map[string]*serverData)
	rows, err := queries.GetServerDatas(context.Background())
	handleFatalErr(err)
	for _, row := range rows {
		data := &serverData{
			DeathBanMinutes:               int(required(row.DeathBanMinutes, "server data death_ban_minutes")),
			WorldBorderRadius:             int(required(row.WorldBorderRadius, "server data world_border_radius")),
			DefaultKothLootFactor:         int(required(row.DefaultKothLootFactor, "server data default_koth_loot_factor")),
			SharpnessLimit:                int(required(row.SharpnessLimit, "server data sharpness_limit")),
			PowerLimit:                    int(required(row.PowerLimit, "server data power_limit")),
			ProtectionLimit:               int(required(row.ProtectionLimit, "server data protection_limit")),
			RegenLimit:                    int(required(row.BardRegenLevel, "server data bard_regen_level")),
			StrengthLimit:                 int(required(row.BardStrengthLevel, "server data bard_strength_level")),
			IsWeaknessEnabled:             required(row.IsWeaknessEnabled, "server data is_weakness_enabled"),
			IsBardPassiveDebuffingEnabled: required(row.IsBardPassiveDebuffingEnabled, "server data is_bard_passive_debuffing_enabled"),
			DtrFreezeTimer:                int(required(row.DtrFreezeTimer, "server data dtr_freeze_timer")),
			DtrMax:                        required(row.DtrMax, "server data dtr_max"),
			OffPeakLivesNeeded:            required(row.OffPeakLivesNeeded, "server data off_peak_lives_needed"),
			Timestamp:                     required(row.Timestamp, "server data timestamp"),
			ServerName:                    required(row.ServerName, "server data server_name"),
			GameModeName:                  required(row.GameModeName, "server data game_mode_name"),
			AttackSpeedName:               required(row.AttackSpeedName, "server data attack_speed_name"),
			IsInitiallyWhitelisted:        required(row.IsInitiallyWhitelisted, "server data is_initially_whitelisted"),

			Deaths:      []death{},
			Events:      []abstractEvent{},
			Koths:       []koth{},
			SupplyDrops: []supplyDrop{},
			// donation
			Messages: []ingameMessage{},
			// Videos         []string TODO
			// TODO -> line items
		}
		serverDatas[data.GameModeName+data.ServerName] = data
	}
	return serverDatas
}

func updateCurrentHcfServerName(serverDatas map[string]*serverData) {
	var currentPotentialHcfServerTimestamp time.Time
	for _, data := range serverDatas {
		if strings.Contains(data.GameModeName, "hcf") && data.Timestamp.After(currentPotentialHcfServerTimestamp) && (currentPotentialHcfServerTimestamp.IsZero() || !data.IsInitiallyWhitelisted) {
			currentHcfServerName = data.ServerName
			currentPotentialHcfServerTimestamp = data.Timestamp
		}
	}
}

func init() {
	for _, serverData := range serverDatas {
		loadServerLists(serverData)
	}
	println("serverdatas init done")
}

// getServerData returns a server's data, adding servers that first appeared after startup.
// isNew means it was just loaded, so its lists already hold whatever announced it. Call it with pagesMu locked.
func getServerData(gameModeName string, serverName string) (data *serverData, isNew bool) {
	key := gameModeName + serverName
	if data, ok := serverDatas[key]; ok {
		return data, false
	}
	data, ok := queryServerDatas()[key]
	if !ok { // no settings in the database yet
		data = &serverData{GameModeName: gameModeName, ServerName: serverName}
	}
	loadServerLists(data)
	serverDatas[key] = data
	updateCurrentHcfServerName(serverDatas)
	return data, true
}

func loadServerLists(serverData *serverData) {
	ctx := context.Background()
	gameModeName, serverName := serverData.GameModeName, serverData.ServerName

	deathRows, err := queries.GetServerDeaths(ctx, db.GetServerDeathsParams{GameModeName: gameModeName, ServerName: serverName})
	handleFatalErr(err)
	var serverDeathRows []db.GetNetworkDeathsRow
	for _, row := range deathRows {
		serverDeathRows = append(serverDeathRows, db.GetNetworkDeathsRow(row))
	}
	serverData.Deaths = toDeaths(serverDeathRows)
	serverData.Events = []abstractEvent{}

	messageRows, err := queries.GetServerMessages(ctx, db.GetServerMessagesParams{GameModeName: gameModeName, ServerName: serverName})
	handleFatalErr(err)
	serverData.Messages = toIngameMessages(messageRows)

	kothRows, err := queries.GetServerKoths(ctx, db.GetServerKothsParams{GameModeName: gameModeName, ServerName: serverName})
	handleFatalErr(err)
	serverData.Koths = []koth{}
	for _, row := range kothRows {
		serverData.Koths = append(serverData.Koths, toKoth(row))
	}

	dropRows, err := queries.GetServerSupplyDrops(ctx, db.GetServerSupplyDropsParams{ServerName: serverName, GameModeName: gameModeName})
	handleFatalErr(err)
	var serverDropRows []db.GetNetworkSupplyDropsRow
	for _, row := range dropRows {
		serverDropRows = append(serverDropRows, db.GetNetworkSupplyDropsRow(row))
	}
	serverData.SupplyDrops = toSupplyDrops(serverDropRows)

	factionRows, err := queries.GetFactions(ctx, db.GetFactionsParams{GameModeName: gameModeName, ServerName: serverName})
	handleFatalErr(err)
	serverData.Factions = []faction{}
	for _, row := range factionRows {
		serverData.Factions = append(serverData.Factions, faction{
			Name:                    required(row.Name, "faction name"),
			PartyUuid:               required(row.PartyUuid, "faction party_uuid"),
			FrozenUntil:             required(row.FrozenUntil, "faction frozen_until"),
			CurrentMaxDtr:           required(row.CurrentMaxDtr, "faction current_max_dtr"),
			CurrentRegenAdjustedDtr: required(row.CurrentRegenAdjustedDtr, "faction current_regen_adjusted_dtr"),
		})
	}

	banditRows, err := queries.GetNewestBandits(ctx, db.GetNewestBanditsParams{GameModeName: gameModeName, ServerName: serverName})
	handleFatalErr(err)
	serverData.Bandits = []bandit{}
	for _, row := range banditRows {
		serverData.Bandits = append(serverData.Bandits, bandit{
			UserUuid:            required(row.UserUuid, "bandit user_uuid"),
			DeathId:             int(required(row.DeathID, "bandit death_id")),
			DeathTimestamp:      required(row.DeathTimestamp, "bandit death_timestamp"),
			ExpirationTimestamp: required(row.ExpirationTimestamp, "bandit expiration_timestamp"),
			BanditMessage:       required(row.BanditMessage, "bandit bandit_message"),
		})
	}
}
