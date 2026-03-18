package main

import (
	"github.com/gin-gonic/gin"
	"github.com/google/uuid"
	"net/http"
)

type Album struct {
	AlbumID  string  `json:"albumID"`
	Name     string  `json:"name"`
	Artist   string  `json:"artist"`
	Price    float64 `json:"price"`
	ImageURL string  `json:"imageUrl"`
}

var albums = []Album{
	{AlbumID: "1", Name: "Blue Train", Artist: "John Coltrane", Price: 56.99, ImageURL: "https://upload.wikimedia.org/wikipedia/en/a/a9/Example.jpg"},
	{AlbumID: "2", Name: "Jeru", Artist: "Gerry Mulligan", Price: 17.99, ImageURL: "https://upload.wikimedia.org/wikipedia/en/a/a9/Example.jpg"},
	{AlbumID: "3", Name: "Sarah Vaughan and Clifford Brown", Artist: "Sarah Vaughan", Price: 39.99, ImageURL: "https://upload.wikimedia.org/wikipedia/en/a/a9/Example.jpg"},
}

func main() {
	router := gin.Default()

	router.GET("/albums/:albumID", getAlbum)
	router.POST("/albums", postAlbum)

	router.Run(":8081")
}


func getAlbum(c *gin.Context) {
    albumID := c.Param("albumID")
    var album Album
	for _, a := range albums {
		if a.AlbumID == albumID {
			album = a
			break
		}
	}
    c.JSON(http.StatusOK, album)
	// response := gin.H{
	// 	"artist": "John Coltrane",
	// 	"title":  "Blue Train",
	// 	"year":   "1957",
	// }
	// c.JSON(http.StatusOK, response)
}

func postAlbum(c *gin.Context) {
	file, err := c.FormFile("image")
	if err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "Missing image file"})
		return
	}

	response := gin.H{
		"albumID":   uuid.New().String(),
		"imageSize": file.Filename, 
	}
	c.JSON(http.StatusCreated, response)
}
