package main

import (
	"fmt"
	"log"

	"github.com/IBM/sarama"
)

type Server struct {
	consumer sarama.Consumer
	producer sarama.SyncProducer
}

func NewServer() *Server {
	consumer, err := sarama.NewConsumer([]string{"localhost:9092"}, nil)
	if err != nil {
		log.Fatalf("Failed to create Kafka consumer: %v", err)
	}
	producer, err := sarama.NewSyncProducer([]string{"localhost:9092"}, nil)
	if err != nil {
		log.Fatalf("Failed to create Kafka producer: %v", err)
	}
	return &Server{consumer: consumer, producer: producer}
}

func (s *Server) ConsumeRequest() {
	partitionConsumer, err := s.consumer.ConsumePartition("request_topic", 0, sarama.OffsetNewest)
	if err != nil {
		log.Fatalf("Failed to consume message: %v", err)
	}
	defer partitionConsumer.Close()

	for msg := range partitionConsumer.Messages() {
		fmt.Printf("Received request: %s\n", string(msg.Value))

		s.SendResponseToKafka("response_topic", "Processed response data")
	}
}

func (s *Server) SendResponseToKafka(topic, response string) {
	msg := &sarama.ProducerMessage{
		Topic: topic, 
		Value: sarama.StringEncoder(response),
	}

	partition, offset, err := s.producer.SendMessage(msg)
	if err != nil {
		log.Fatalf("Failed to send message to Kafka: %v", err)
	}
	fmt.Printf("Response sent to partition %d with offset %d\n", partition, offset)
}

func main() {
	server := NewServer()
	server.ConsumeRequest()
}
