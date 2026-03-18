package main

import (
	"context"
	"log"
	"strings"

	sw "server/go"

	"github.com/segmentio/kafka-go"
	"go.mongodb.org/mongo-driver/bson"
)


func main() {
	sw.InitMongoDB()

	reader := kafka.NewReader(kafka.ReaderConfig{
		Brokers: []string{"localhost:9092"},
		Topic:   "album-review-topic",
		GroupID: "review-consumer-group",
	})
	defer reader.Close()

	log.Println("Kafka consumer started...")

	for {
		sem := make(chan struct{}, 30)

		msg, err := reader.ReadMessage(context.Background())
		if err != nil {
			log.Println("Kafka read error:", err)
			continue
		}
		sem <- struct{}{}
        
		go func(m kafka.Message) {
				defer func() { <-sem }()
				handleReviewMessage(string(m.Value))
		}(msg)
	}
}
func handleReviewMessage(msg string) {
	parts := strings.Split(msg, ":")
	if len(parts) != 2 {
		log.Println("Invalid review message format:", msg)
		return
	}

	likeornot, albumID := parts[0], parts[1]

	update := bson.M{}
	if likeornot == "like" {
		update = bson.M{"$inc": bson.M{"likes": 1}}
	} else {
		update = bson.M{"$inc": bson.M{"dislikes": 1}}
	}

	filter := bson.M{"album_id": albumID}
	_, err := sw.AlbumCollection.UpdateOne(context.TODO(), filter, update)
	if err != nil {
		log.Println("Mongo update failed:", err)
	} else {
		log.Printf("Processed review %s for album %s\n", likeornot, albumID)
	}
}