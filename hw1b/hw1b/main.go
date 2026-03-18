package main

import (
    "net/http"
    "github.com/google/uuid"
    "github.com/gin-gonic/gin"
)

// album represents data about a record album.
type album struct {
    AlbumID  string  `json:"albumId"`
    Name     string  `json:"name"`
    Artist   string  `json:"artist"`
    Price    float64 `json:"price"`
    ImageURL string  `json:"imageUrl"`
}

// albums slice to seed record album data.
var albums = []album{
    {AlbumID: "1", Name: "Blue Train", Artist: "John Coltrane", Price: 56.99, ImageURL: "https://example.com/blue-train.jpg"},
    {AlbumID: "1", Name: "Jeru", Artist: "Gerry Mulligan", Price: 17.99, ImageURL: "https://example.com/blue-train.jpg"},
    {AlbumID: "1", Name: "Sarah Vaughan and Clifford Brown", Artist: "Sarah Vaughan", Price: 39.99, ImageURL: "https://example.com/blue-train.jpg"},
}

func main() {
    router := gin.Default()
    router.GET("/albums", getAlbums)
    // router.GET("/albums/:id", getAlbumByID)
    router.POST("/albums", postAlbums)

    router.Run(":8081")
}

// getAlbums responds with the list of all albums as JSON.
func getAlbums(c *gin.Context) {
    c.IndentedJSON(http.StatusOK, albums)
}

// postAlbums adds an album from JSON received in the request body.
func postAlbums(c *gin.Context) {
    var newAlbum album

    // Call BindJSON to bind the received JSON to
    // newAlbum.
    if err := c.BindJSON(&newAlbum); err != nil {
        return
    }
    newAlbum.AlbumID = uuid.New().String()
    // Add the new album to the slice.
    albums = append(albums, newAlbum)
    c.IndentedJSON(http.StatusCreated, newAlbum)
}

// getAlbumByID locates the album whose ID value matches the id
// parameter sent by the client, then returns that album as a response.
func getAlbumByID(c *gin.Context) {
    id := c.Param("id")

    // Loop over the list of albums, looking for
    // an album whose ID value matches the parameter.
    for _, a := range albums {
        if a.AlbumID == id {
            c.IndentedJSON(http.StatusOK, a)
            return
        }
    }
    c.IndentedJSON(http.StatusNotFound, gin.H{"message": "album not found"})
}