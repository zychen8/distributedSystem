package org.example;

import io.swagger.client.ApiClient;
import io.swagger.client.ApiException;
import io.swagger.client.api.DefaultApi;
import io.swagger.client.model.AlbumInfo;
import io.swagger.client.model.AlbumsProfile;
import io.swagger.client.model.ImageMetaData;

import java.io.File;

public class TestClient {
    public static void main(String[] args) {
        String serverUrl = "https://virtserver.swaggerhub.com/IGORTON/AlbumStore/1.0.0";
        ApiClient client = new ApiClient();
        client.setBasePath(serverUrl);

        DefaultApi apiInstance = new DefaultApi(client);

        String albumID = "12345";
        try {
            System.out.println("Testing GET /albums/{albumID}...");
            AlbumInfo album = apiInstance.getAlbumByKey(albumID);
            System.out.println("Album Info: " + album.toString());
        } catch (ApiException e) {
            System.err.println("GET Request Failed: " + e.getMessage());
        }

        try {
            System.out.println("Testing POST /albums...");
            File image = new File("../example.jpg");
            AlbumsProfile profile = new AlbumsProfile();
            ImageMetaData response = apiInstance.newAlbum(image, profile);
            System.out.println("POST Response: " + response.toString());
        } catch (ApiException e) {
            System.err.println("POST Request Failed: " + e.getMessage());
        }
    }
}
