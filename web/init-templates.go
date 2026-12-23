package main

import (
	"bytes"
	"embed"
	"html/template"
	"math/rand"
	"sync"
)

// The frontend is built into the program, so it runs from any folder. /mz-map/ is not: it stays a folder on disk.
//
//go:embed frontend/*.gohtml frontend/*.js frontend/*.css frontend/*.png frontend/*.jpg
var frontendFiles embed.FS

type serverTemplateData struct {
	CurrentPlayers []onlinePlayer
}

var mainTemplate = func() *template.Template {
	mainTemplate, err := template.ParseFS(frontendFiles,
		"frontend/index.gohtml",
		"frontend/index-videos.gohtml",
		"frontend/index-main.gohtml",
		"frontend/index-main-top.gohtml",
		"frontend/index-main-bottom.gohtml",
		"frontend/index-events.gohtml",
		"frontend/index-donations.gohtml",
		"frontend/index-deaths.gohtml",
		"frontend/index-content.gohtml",
		"frontend/index-content-side-title.gohtml",
		"frontend/index-content-side-body.gohtml",
		"frontend/index-content-main-title.gohtml",
		"frontend/index-content-main-body.gohtml")
	handleFatalErr(err)
	println("main template done")
	return mainTemplate
}()

func getMainTemplateBytes(gameModeName string) []byte {
	serverTemplateDatas := make(map[string]serverTemplateData)
	for gameModeName := range serverDatas {
		var serverTemplateData serverTemplateData
		for _, currentPlayer := range networkPlayers {
			if gameModeName == currentPlayer.GameModeName {
				serverTemplateData.CurrentPlayers = append(serverTemplateData.CurrentPlayers, currentPlayer)
			}
		}
		serverTemplateDatas[gameModeName] = serverTemplateData
	}

	var backgroundImage redditImagePost
	if len(redditImagePosts) > 0 {
		backgroundImage = redditImagePosts[rand.Intn(len(redditImagePosts))]
	}

	var buffer bytes.Buffer
	handleFatalErr(mainTemplate.Execute(&buffer, struct {
		GameModeName       string
		BackgroundImageUrl redditImagePost
		NetworkPlayers     []onlinePlayer
		ServerDatas        map[string]*serverData
		NewPlayers         []newPlayer
		ContentData        map[gameModeTips][]tip

		Messages             []ingameMessage
		Announcements        []discordMessage
		Changelog            []discordMessage
		DiscordMessages      []discordMessage
		Donations            []order
		LineItemData         []lineItemData
		RedditVideos         []redditVideoPost
		DiscordId            string
		CurrentHcfServerName string
		Deaths               []death
		Events               []abstractEvent
		Koths                []koth
		SupplyDrops          []supplyDrop

		ServerTemplateDatas map[string]serverTemplateData
	}{
		GameModeName:       gameModeName,
		BackgroundImageUrl: backgroundImage,
		NetworkPlayers:     networkPlayers,
		ServerDatas:        serverDatas,
		NewPlayers:         newPlayers,
		ContentData:        contentData,

		Messages:             messages,
		Announcements:        announcements,
		Changelog:            changelog,
		DiscordMessages:      discordMessages,
		Donations:            donations,
		LineItemData:         lineItemDatas,
		RedditVideos:         redditVideoPosts,
		DiscordId:            "1245300045188956252",
		CurrentHcfServerName: currentHcfServerName,
		Deaths:               deaths,
		Events:               events,
		Koths:                koths,
		SupplyDrops:          supplyDrops,

		ServerTemplateDatas: serverTemplateDatas,
	}))
	return buffer.Bytes()
}

// pagesMu guards the pages and the data they are rendered from once the website is running.
var pagesMu sync.RWMutex
var home []byte
var mz []byte
var hcf []byte

// renderPages renders every page again. Call it with pagesMu locked.
func renderPages() {
	home = getMainTemplateBytes("hub")
	hcf = getMainTemplateBytes("hcf" + currentHcfServerName)
	mz = getMainTemplateBytes("mz")
}
