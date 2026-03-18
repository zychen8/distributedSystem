package org.example;

public class Album {
    private String albumId;
    private String name;
    private String artist;
    private double price;
    private String imageUrl;

    public Album(String albumId, String name, String artist, double price, String imageUrl) {
        this.albumId = albumId;
        this.name = name;
        this.artist = artist;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public String getAlbumId() { return albumId; }
    public String getName() { return name; }
    public String getArtist() { return artist; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }


    public void setAlbumId(String albumId) { this.albumId = albumId; }
    public void setName(String name) { this.name = name; }
    public void setArtist(String artist) { this.artist = artist; }
    public void setPrice(double price) { this.price = price; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

}
