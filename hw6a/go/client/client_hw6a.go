package main

import (
	"bytes"
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"
	"sync"
	"time"
)

type RequestStats struct {
	SuccessfulRequests int
	FailedRequests     int
	PostLatencies      []time.Duration
	GetLatencies       []time.Duration
	PostTimes          []time.Time
	GetTimes           []time.Time
}

func main() {
	if len(os.Args) != 5 {
		fmt.Println("Usage: go run client.go <numThreads> <numGroups> <delaySecs> <serverURL>")
		return
	}

	numThreads := parseArg(os.Args[1])
	numGroups := parseArg(os.Args[2])
	delay := parseArg(os.Args[3])
	serverURL := os.Args[4]

	client := NewClient(serverURL)
	client.RunTest(numThreads, numGroups, delay)
}

func parseArg(arg string) int {
	var val int
	_, err := fmt.Sscanf(arg, "%d", &val) 
	if err != nil {
			log.Fatalf("Invalid argument format: %v", err)
	}
	return val
}


type Client struct {
	serverURL string
	stats     RequestStats
	lastAlbumID string
}

func NewClient(serverURL string) *Client {
	return &Client{serverURL: serverURL}
}

func (c *Client) RunTest(threadGroupSize, numThreadGroups, delay int) {
	fmt.Printf("Configured test with %d threads per group, %d groups, and a %d second delay between groups.\n", threadGroupSize, numThreadGroups, delay)
	fmt.Printf("Server URL: %s\n", c.serverURL)

	c.stats = RequestStats{}
	imagePath := "example.jpg"
	if _, err := os.Stat(imagePath); os.IsNotExist(err) {
		log.Fatalf("Image file '%s' does not exist.\n", imagePath)
	}

	var wg sync.WaitGroup
	semaphore := make(chan struct{}, 30)
	for group := 0; group < numThreadGroups; group++ {
		if group > 0 {
			time.Sleep(time.Duration(delay) * time.Second)
		}

		for thread := 0; thread < threadGroupSize; thread++ {
			wg.Add(1)
			go func() {
				defer wg.Done()
				c.testRequests(1000, semaphore)
			}()
		}
	}

	wg.Wait()
	c.printTestResults()
}

func (c *Client) testRequests(numRequests int, semaphore chan struct{}) {
	for i := 0; i < numRequests; i++ {
		semaphore <- struct{}{} 
		// POST Request
		postStart := time.Now()
		albumID := c.sendPostRequest()
		postLatency := time.Since(postStart)

		if albumID == "" && c.lastAlbumID != "" {
			albumID = c.lastAlbumID
			log.Println("POST failed, using last successful albumID:", albumID)
		} else if albumID != "" {
			c.lastAlbumID = albumID
		}

		// GET Request
		getStart := time.Now()
		successGet := c.sendGetRequest(albumID)
		getLatency := time.Since(getStart)

		if albumID != "" && successGet {
			c.stats.SuccessfulRequests++
		} else {
			c.stats.FailedRequests++
		}

		c.stats.PostLatencies = append(c.stats.PostLatencies, postLatency)
		c.stats.GetLatencies = append(c.stats.GetLatencies, getLatency)
		c.stats.PostTimes = append(c.stats.PostTimes, postStart)
		c.stats.GetTimes = append(c.stats.GetTimes, getStart)
		<-semaphore
	}
}

func (c *Client) sendPostRequest() string {
	url := fmt.Sprintf("%s/add", c.serverURL)
	client := &http.Client{
		Transport: &http.Transport{
			MaxIdleConnsPerHost: 100,
		},
	}

	// Data for the new album
	albumData := map[string]interface{}{
		"name":   "Blue Train",
		"artist": "John Coltrane",
		"price":  20.99,
	}

	// Convert data to JSON
	jsonData, err := json.Marshal(albumData)
	if err != nil {
		log.Println("Error marshalling POST data:", err)
		return ""
	}

	req, err := http.NewRequest("POST", url, bytes.NewReader(jsonData))
	if err != nil {
		log.Println("Request failed:", err)
		return ""
	}

	// Set Content-Type header
	req.Header.Set("Content-Type", "application/json")

	resp, err := client.Do(req)
	if err != nil {
		log.Println("Error sending POST request:", err)  // Separate POST error handling
		return ""
	}

	if resp.StatusCode >= 400 {
		log.Println("POST request failed with status code:", resp.StatusCode)
		return ""
	}

	// Extract the albumID from the response
	var response map[string]interface{}
	err = json.NewDecoder(resp.Body).Decode(&response)
	if err != nil {
		log.Println("Error decoding POST response:", err)
		return ""
	}

	albumID, ok := response["albumID"].(string)
	if !ok {
		log.Println("Invalid response format for albumID")
		return ""
	}

	return albumID
}

func (c *Client) sendGetRequest(albumID string) bool {
	// log.Println(albumID)
	
	if albumID == "" {
		log.Println("AlbumID is empty, cannot send GET request")
		return false
	}
	
	url := fmt.Sprintf("%s/album/%s", c.serverURL, albumID)
	// log.Printf("Sending GET request to URL: %s", url)
	client := &http.Client{}
	req, err := http.NewRequest("GET", url, nil)

	if err != nil {
		log.Println("Error creating GET request::", err)
		return false
	}

	// log.Printf("GET request created: Method=%s, URL=%s, Headers=%v", req.Method, req.URL, req.Header)

	// log.Printf("Sending GET request to URL: %s", req.URL.String())
	resp, err := client.Do(req)

	if err != nil {
    log.Println("Error sending GET request:", err)
    return false
	}

	if resp.StatusCode >= 400 {
		log.Println("GET request failed with status code:", resp.StatusCode)
		return false
	}

	return true
}

func (c *Client) printTestResults() {
	totalRequests := c.stats.SuccessfulRequests + c.stats.FailedRequests
	duration := time.Since(c.stats.PostTimes[0]).Seconds()

	throughput := float64(totalRequests) / duration

	fmt.Printf("Test completed in %.2f seconds\n", duration)
	fmt.Printf("Total requests: %d\n", totalRequests)
	fmt.Printf("Successful requests: %d\n", c.stats.SuccessfulRequests)
	fmt.Printf("Failed requests: %d\n", c.stats.FailedRequests)
	fmt.Printf("Throughput: %.2f requests/sec\n", throughput)

	c.printLatencyStats("POST", c.stats.PostLatencies)
	c.printLatencyStats("GET", c.stats.GetLatencies)
}

func (c *Client) printLatencyStats(requestType string, latencies []time.Duration) {
	if len(latencies) == 0 {
		return
	}

	min, max, mean, median, p99 := calculateLatencyStats(latencies)

	fmt.Printf("%s Latency Statistics:\n", requestType)
	fmt.Printf("Min: %v\n", min)
	fmt.Printf("Max: %v\n", max)
	fmt.Printf("Mean: %v\n", mean)
	fmt.Printf("Median: %v\n", median)
	fmt.Printf("P99: %v\n", p99)
}

func calculateLatencyStats(latencies []time.Duration) (min, max, mean, median, p99 time.Duration) {
	min, max, mean, median, p99 = latencies[0], latencies[0], 0, latencies[len(latencies)/2], latencies[int(float64(len(latencies))*0.99)]
	for _, latency := range latencies {
		if latency < min {
			min = latency
		}
		if latency > max {
			max = latency
		}
		mean += latency
	}

	mean /= time.Duration(len(latencies))
	return
}
