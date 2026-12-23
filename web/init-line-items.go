package main

import "context"

type lineItemData struct {
	GameModeName     string
	ItemName         string
	ItemPriceInCents int
	ItemDescription  string
	IsPlural         bool

	ItemPriceInDollars int
}

var lineItemDatas = func() []lineItemData {
	var slice []lineItemData
	rows, err := queries.GetLineItems(context.Background())
	handleFatalErr(err)
	for _, row := range rows {
		item := lineItemData{
			GameModeName:     required(row.GameModeName, "line item game_mode_name"),
			ItemName:         required(row.LineItemName, "line item line_item_name"),
			ItemPriceInCents: int(required(row.ValueInCents, "line item value_in_cents")),
			ItemDescription:  required(row.Description, "line item description"),
			IsPlural:         required(row.IsPlural, "line item is_plural"),
		}
		item.ItemPriceInDollars = item.ItemPriceInCents / 100.0
		slice = append(slice, item)
	}
	println("line items done")
	return slice
}()
