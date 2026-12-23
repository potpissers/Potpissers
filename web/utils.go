package main

import (
	"encoding/json"
	"io"
	"log"
	"net/http"
)

func handleFatalErr(err error) {
	if err != nil {
		log.Fatal(err)
	}
}
func handleGetFatalJsonT[T any](request *http.Request) T {
	resp, err := (&http.Client{}).Do(request)
	if err != nil {
		log.Fatal(err)
	}
	defer resp.Body.Close()
	return getFatalJsonT[T](resp)
}

func getFatalJsonT[T any](resp *http.Response) T {
	var messages T
	//	println(resp.StatusCode)
	handleFatalErr(json.NewDecoder(resp.Body).Decode(&messages))
	return messages
}

func getMojangApiUuidRequest(username string) (*http.Response, error) {
	return http.Get(minecraftUsernameLookupUrl + username)
}

// required unwraps a column that must not be null. The generated types are all pointers, see queries.sql.
func required[T any](value *T, name string) T {
	if value == nil {
		log.Fatalf("database returned null for %s", name)
	}
	return *value
}

func getFatalRequest(method string, url string, body io.Reader) *http.Request {
	req, err := http.NewRequest(method, url, body)
	handleFatalErr(err)
	return req
}
