package main

import (
	"context"
	"fmt"
	sw "main/go"
	"os"
	"sort"
	"strconv"
	"sync"
	"time"
)

type Metrics struct {
	mu              	sync.Mutex
	PostDurations   	[]time.Duration
	ReviewDurations 	[]time.Duration
	GetLikesDurations []time.Duration
	PostSuccess     	int
	PostFail        	int
	ReviewSuccess   	int
	ReviewFail      	int
	GetLikesSuccess   int
	GetLikesFail      int
}

func (m *Metrics) AddPost(duration time.Duration, success bool) {
	m.mu.Lock()
	defer m.mu.Unlock()
	m.PostDurations = append(m.PostDurations, duration)
	if success {
		m.PostSuccess++
	} else {
		m.PostFail++
	}
}

func (m *Metrics) AddReview(duration time.Duration, success bool) {
	m.mu.Lock()
	defer m.mu.Unlock()
	m.ReviewDurations = append(m.ReviewDurations, duration)
	if success {
		m.ReviewSuccess++
	} else {
		m.ReviewFail++
	}
}

func (m *Metrics) AddGetLikes(duration time.Duration, success bool) {
	m.mu.Lock()
	defer m.mu.Unlock()
	m.GetLikesDurations = append(m.GetLikesDurations, duration)
	if success {
		m.GetLikesSuccess++
	} else {
		m.GetLikesFail++
	}
}

func main() {
	if len(os.Args) != 5 {
		fmt.Println("Usage: go run main.go <threadGroupSize> <numThreadGroups> <delaySeconds> <baseURL>")
		return
	}
	threadGroupSize, _ := strconv.Atoi(os.Args[1])
	numGroups, _ := strconv.Atoi(os.Args[2])
	delaySeconds, _ := strconv.Atoi(os.Args[3])
	baseURL := os.Args[4]

	totalThreads := threadGroupSize * numGroups
	metrics := &Metrics{}
	var wg sync.WaitGroup
	start := time.Now()

	for g := 0; g < numGroups; g++ {
		for t := 0; t < threadGroupSize; t++ {
			wg.Add(1)
			go func() {
				defer wg.Done()
				runLoop(100, baseURL, metrics)
			}()
		}
		time.Sleep(time.Duration(delaySeconds) * time.Second)
	}

	wg.Wait()
	totalTime := time.Since(start)

	fmt.Printf("totalTime: %v\n", totalTime)
	fmt.Printf("totalThreads: %d\n", totalThreads)
	fmt.Printf("totalRequests: %d\n", totalThreads*100*4)
	fmt.Printf("Throughput: %.2f req/s\n", float64(totalThreads*100*4)/totalTime.Seconds())

	summarize("POST", metrics.PostDurations, metrics.PostSuccess, metrics.PostFail)
	summarize("Review", metrics.ReviewDurations, metrics.ReviewSuccess, metrics.ReviewFail)
	summarize("GetLikes", metrics.GetLikesDurations, metrics.GetLikesSuccess, metrics.GetLikesFail)
}

func runLoop(n int, baseURL string, metrics *Metrics) {
	cfg := sw.NewConfiguration()
	cfg.BasePath = baseURL
	client := sw.NewAPIClient(cfg)
	imgFile, _ := os.Open("example.jpg")

	for i := 0; i < n; i++ {		
		profile := sw.AlbumsProfile{Artist: "Test", Title: "Test", Year: "2025"}

		start := time.Now()
		result, resp, err := client.DefaultApi.NewAlbum(context.Background(), imgFile, profile)
		duration := time.Since(start)
		imgFile.Close()
		metrics.AddPost(duration, err == nil && resp.StatusCode == 200)
		if err != nil || resp.StatusCode != 200 {
			// print error message
			fmt.Println(err)
			continue
		}

		// 2 likes + 1 dislike
		for j := 0; j < 3; j++ {
			action := "like"
			if j == 2 {
				action = "dislike"
			}
			start := time.Now()
			resp, err := client.LikeApi.Review(context.Background(), action, result.AlbumID)
			duration := time.Since(start)
			metrics.AddReview(duration, err == nil && resp.StatusCode == 200)
		}

		for j := 0; j < 3; j++ {
			start := time.Now()
			_, resp, err := client.LikeApi.GetLikes(context.Background(), result.AlbumID)
			duration := time.Since(start)
			success := err == nil && resp.StatusCode == 200
			metrics.AddGetLikes(duration, success)
		}
	}
}

func summarize(name string, durations []time.Duration, success, fail int) {
	if len(durations) == 0 {
		fmt.Printf("\n[%s summary] No valid data\n", name)
		return
	}
	sort.Slice(durations, func(i, j int) bool { return durations[i] < durations[j] })
	mean := time.Duration(0)
	for _, d := range durations {
		mean += d
	}
	mean /= time.Duration(len(durations))
	p99 := durations[int(0.99*float64(len(durations)))]
	median := durations[len(durations)/2]
	min := durations[0]
	max := durations[len(durations)-1]

	fmt.Printf("\n[%s summary]\n", name)
	fmt.Printf("success: %d, fail: %d\n", success, fail)
	fmt.Printf("mean: %v, medium: %v, P99: %v, min: %v, max: %v\n", mean, median, p99, min, max)
}
