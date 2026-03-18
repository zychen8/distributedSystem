package org.example;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.types.ObjectId;

public class AlbumDao {
    private final MongoCollection<Document> collection;

    public AlbumDao() {
        MongoDatabase database = MongoDBClient.getDatabase();
        this.collection = database.getCollection("albums");
    }

    public void insertAlbum(Album album) {
        Document doc = new Document("_id", new ObjectId())
                .append("name", album.getName())
                .append("artist", album.getArtist())
                .append("price", album.getPrice())
                .append("imageUrl", album.getImageUrl());
        collection.insertOne(doc);
    }

    public Document getAlbumById(String id) {
        return collection.find(Filters.eq("_id", new ObjectId(id))).first();
    }
}

