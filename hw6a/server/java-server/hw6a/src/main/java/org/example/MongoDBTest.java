package org.example;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class MongoDBTest {
    public static void main(String[] args) {
        String uri = "mongodb://localhost:27017"; // MongoDB 连接地址
        String dbName = "AlbumStore"; // 你的数据库名称

        try (MongoClient mongoClient = MongoClients.create(uri)) {
            MongoDatabase database = mongoClient.getDatabase(dbName);
            System.out.println("✅ Successfully connected to MongoDB!");

            // 测试插入一条数据
            MongoCollection<Document> collection = database.getCollection("albums");
            Document newAlbum = new Document("title", "Blue Train")
                    .append("artist", "John Coltrane")
                    .append("price", 56.99)
                    .append("imageUrl", "https://example.com/album.jpg");
            collection.insertOne(newAlbum);
            System.out.println("✅ Successfully inserted test album!");

            // 测试查询数据
            Document foundAlbum = collection.find(new Document("title", "Blue Train")).first();
            if (foundAlbum != null) {
                System.out.println("✅ Found album: " + foundAlbum.toJson());
            } else {
                System.out.println("❌ Album not found.");
            }
        } catch (Exception e) {
            System.out.println("❌ MongoDB Connection Error: " + e.getMessage());
        }
    }
}
