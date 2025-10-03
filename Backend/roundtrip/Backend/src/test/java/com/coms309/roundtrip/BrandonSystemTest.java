package com.coms309.roundtrip;

import com.coms309.roundtrip.songs.SongService;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.coms309.roundtrip.songs.SongService;
import com.coms309.roundtrip.user.User;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import static io.restassured.RestAssured.*;
        import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@RunWith(SpringRunner.class)
public class BrandonSystemTest {

    @LocalServerPort
    int port;



    @Before
    public void setUp() {
        RestAssured.port = port;
     //   RestAssured.baseURI = "http://localhost";
    }


    private void deleteAlbumIfExists(String title, int creatorId) {
        try {
            // Make a GET request to retrieve the list of albums
            Response getAlbumResponse = given()
                    .when()
                    .get("/albums")
                    .then()
                    .log().ifError()
                    .extract()
                    .response();

            // Log the response for debugging
            System.out.println("GET /albums Response Status: " + getAlbumResponse.statusCode());
            System.out.println("Response Body: " + getAlbumResponse.getBody().asString());

            if (getAlbumResponse.statusCode() == 200) {
                // Extract the list of albums
                List<Map<String, Object>> albums = getAlbumResponse.jsonPath().getList("$");

                // Find the album with the matching title and creator ID
                for (Map<String, Object> album : albums) {
                    String albumTitle = (String) album.get("title");
                    Map<String, Object> creator = (Map<String, Object>) album.get("creator");
                    int albumCreatorId = (int) creator.get("id");

                    if (title.equals(albumTitle) && creatorId == albumCreatorId) {
                        int albumId = (int) album.get("albumId");
                        System.out.println("Deleting Album ID: " + albumId);

                        // Delete the matching album
                        given()
                                .when()
                                .delete("/albums/" + albumId)
                                .then()
                                .log().ifError()
                                .statusCode(200);
                        return;
                    }
                }

                System.out.println("No matching album found for deletion: " + title);
            } else if (getAlbumResponse.statusCode() == 404) {
                System.out.println("No albums found.");
            } else {
                System.out.println("Unexpected response status: " + getAlbumResponse.statusCode());
            }
        } catch (Exception e) {
            // Handle exceptions and log the error
            System.out.println("An error occurred while trying to delete the album: " + e.getMessage());
        }
    }





    private void deleteLikeByUserAndSong(Long userId, Long songId) {
        try {
            Response getLikesResponse = given()
                    .baseUri(RestAssured.baseURI)
                    .port(RestAssured.port)
                    .when()
                    .get("/likes/user/" + userId)
                    .then()
                    .log().ifError()
                    .extract()
                    .response();

            System.out.println("GET /likes/user/" + userId + " Response Status: " + getLikesResponse.statusCode());
            System.out.println("Response Body: " + getLikesResponse.getBody().asString());

            if (getLikesResponse.statusCode() == 200) {
                List<Map<String, Object>> likes = getLikesResponse.jsonPath().getList("message");

                if (likes != null && !likes.isEmpty()) {
                    for (Map<String, Object> like : likes) {
                        Map<String, Object> song = (Map<String, Object>) like.get("song_id");
                        Long likeSongId = ((Number) song.get("songId")).longValue();
                        if (likeSongId.equals(songId)) {
                            Long likeId = ((Number) like.get("likeId")).longValue();

                            Response getLikeResponse = given()
                                    .baseUri(RestAssured.baseURI)
                                    .port(RestAssured.port)
                                    .when()
                                    .get("/likes/" + likeId)
                                    .then()
                                    .log().ifError()
                                    .extract()
                                    .response();

                            System.out.println("GET /likes/" + likeId + " Response Status: " + getLikeResponse.statusCode());
                            System.out.println("Response Body: " + getLikeResponse.getBody().asString());

                            if (getLikeResponse.statusCode() == 200) {
                                given()
                                        .baseUri(RestAssured.baseURI)
                                        .port(RestAssured.port)
                                        .when()
                                        .delete("/likes/" + likeId)
                                        .then()
                                        .log().ifError()
                                        .statusCode(200);
                                System.out.println("Like with ID " + likeId + " deleted.");
                            } else {
                                System.out.println("Unexpected response status while deleting like: " + getLikeResponse.statusCode());
                            }
                            break; // Exit the loop after deleting the like
                        }
                    }
                } else {
                    System.out.println("No likes found for user ID: " + userId);
                }
            } else {
                System.out.println("Unexpected response status: " + getLikesResponse.statusCode());
            }
        } catch (Exception e) {
            System.out.println("An error occurred while trying to delete the like: " + e.getMessage());
        }
    }




    @Test
    public void testAddAlbum() {
        String albumTitle = "Elvis Hits Deluxe";
        int creatorId = 15; // Adjust to a valid creator ID in your system

        deleteAlbumIfExists(albumTitle, creatorId);

        // Define the album details
        Map<String, Object> albumDetails = new HashMap<>();
        albumDetails.put("title", albumTitle);
        albumDetails.put("creator", Map.of("id", creatorId));
        albumDetails.put("releaseDate", "2003/10/30");

        // Post a new album
        Response response = given()
                .contentType(ContentType.JSON)
                .body(albumDetails)
                .when()
                .post("/albums")
                .then()
                .log().all()
                .statusCode(200)
                .body("message", equalTo("Album posted."))
                .extract()
                .response();

        String message = response.jsonPath().getString("message");

        assertEquals("Album posted.", message);
    }


    @Test
    public void testUpdateAlbum() {
        // Prepare request body for updating album
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("title", "Elvis Hits Deluxe Edition 2");

        // Assuming album with ID 17 exists
        long albumId = 21;

        // Send PUT request
        Response response = given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .put("/albums/" + albumId)
                .then()
                .statusCode(200) // Expecting HTTP 200 for success
                .body("message", equalTo("Album updated."))
                .extract().response();

        // Validate the response
        String message = response.jsonPath().getString("message");
        assertEquals("Album updated.", message);
    }


    @Test
    public void testAddLike() {
        deleteLikeByUserAndSong(1L, 42L);
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", 1L);
        payload.put("songId", 42L);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/likes")
                .then()
                .statusCode(200) // Ensure correct HTTP status for resource creation
                .body("message", equalTo("Like posted.")); // Validate JSON message field
    }


    @Test
    public void testCreatePlaylist() {
        String playlistName = "Playlist Test";
        int ownerId = 1; // Adjust to a valid owner ID in your system

        // Clean up by deleting the playlist if it already exists
        deletePlaylistIfExists(playlistName, ownerId);

        // Define the playlist details
        Map<String, Object> playlistDetails = new HashMap<>();
        playlistDetails.put("name", playlistName);
        playlistDetails.put("owner", Map.of("id", ownerId));
        playlistDetails.put("shared", false);

        // Post a new playlist
        Response response = given()
                .contentType(ContentType.JSON)
                .body(playlistDetails)
                .when()
                .post("/playlists")
                .then()
                .log().all()
                .statusCode(200) // Expect HTTP 200 for success
                .body("message", equalTo("Playlist posted."))
                .extract()
                .response();

        String message = response.jsonPath().getString("message");
        assertEquals("Playlist posted.", message);
    }

    // Helper method to delete a playlist by name and owner ID
    private void deletePlaylistIfExists(String name, int ownerId) {
        try {
            // Make a GET request to retrieve the list of playlists
            Response getPlaylistsResponse = given()
                    .when()
                    .get("/playlists")
                    .then()
                    .log().ifError()
                    .extract()
                    .response();

            System.out.println("GET /playlists Response Status: " + getPlaylistsResponse.statusCode());
            System.out.println("Response Body: " + getPlaylistsResponse.getBody().asString());

            if (getPlaylistsResponse.statusCode() == 200) {
                // Extract the list of playlists
                List<Map<String, Object>> playlists = getPlaylistsResponse.jsonPath().getList("$");

                // Find the playlist with the matching name and owner ID
                for (Map<String, Object> playlist : playlists) {
                    String playlistName = (String) playlist.get("name");
                    Map<String, Object> owner = (Map<String, Object>) playlist.get("owner");
                    int playlistOwnerId = (int) owner.get("id");

                    if (name.equals(playlistName) && ownerId == playlistOwnerId) {
                        int playlistId = (int) playlist.get("playlistId");
                        System.out.println("Deleting Playlist ID: " + playlistId);

                        // Delete the matching playlist
                        given()
                                .when()
                                .delete("/playlists/" + playlistId)
                                .then()
                                .log().ifError()
                                .statusCode(200);
                        return;
                    }
                }

                System.out.println("No matching playlist found for deletion: " + name);
            } else if (getPlaylistsResponse.statusCode() == 404) {
                System.out.println("No playlists found.");
            } else {
                System.out.println("Unexpected response status: " + getPlaylistsResponse.statusCode());
            }
        } catch (Exception e) {
            // Handle exceptions and log the error
            System.out.println("An error occurred while trying to delete the playlist: " + e.getMessage());
        }
    }





}
