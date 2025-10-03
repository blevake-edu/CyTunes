package com.coms309.roundtrip;


import com.coms309.roundtrip.songs.SongService;
import com.coms309.roundtrip.user.User;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.Before;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@RunWith(SpringRunner.class)
public class KeeganSystemTest {

    @Autowired
    private SongService songService;
    @LocalServerPort
    int port;

    @Before
    public void setup() {
        //RestAssured.baseURI = "http:/localhost";
        RestAssured.port = port; // Change this to your port
    }

    private void deleteUserIfExists(String username) {
        try {
            // Make a GET request to check if the user exists
            Response getUserResponse = given()
                    .when()
                    .get("/users/username/" + username)
                    .then()
                    .log().ifError()  // Log errors if they occur
                    .extract()
                    .response();

            // Log the entire response for debugging
            System.out.println("GET /users/username/" + username + " Response Status: " + getUserResponse.statusCode());
            System.out.println("Response Body: " + getUserResponse.getBody().asString());

            if (getUserResponse.statusCode() == 200) {
                // Adjust the path based on your actual JSON structure
                String userId = getUserResponse.jsonPath().getString("user.id");
                System.out.println("User ID to delete: " + userId);

                // Ensure the userId is not null
                if (userId != null) {
                    given()
                            .when()
                            .delete("/users/" + userId)
                            .then()
                            .log().ifError()  // Log errors if they occur
                            .statusCode(200);
                } else {
                    System.out.println("User ID is null, unable to delete.");
                }
            } else if (getUserResponse.statusCode() == 404) {
                System.out.println("User does not exist: " + username);
            } else {
                System.out.println("Unexpected response status: " + getUserResponse.statusCode());
            }
        } catch (Exception e) {
            // Handle exceptions and log the error
            System.out.println("An error occurred while trying to delete the user: " + e.getMessage());
        }
    }



    private void deleteSongIfExists(String title, Long artistId) {
        try {
            // Make a GET request to fetch songs for the given artist
            Response getArtistSongsResponse = given()
                    .when()
                    .get("/artist/" + artistId + "/songs")
                    .then()
                    .log().ifError()  // Log errors if they occur
                    .extract()
                    .response();

            // Log the response for debugging
            System.out.println("GET /songs/" + artistId + "/songs Response Status: " + getArtistSongsResponse.statusCode());
            System.out.println("Response Body: " + getArtistSongsResponse.getBody().asString());

            if (getArtistSongsResponse.statusCode() == 200) {
                // Extract the list of songs
                List<Map<String, Object>> songs = getArtistSongsResponse.jsonPath().getList("song");

                if (songs != null) {
                    boolean songFound = false;
                    for (Map<String, Object> song : songs) {
                        if (title.equals(song.get("title"))) {
                            String songId = String.valueOf(song.get("songId"));

                            // Log the extracted songId
                            System.out.println("Song ID to delete: " + songId);

                            given()
                                    .when()
                                    .delete("/songs/" + songId)
                                    .then()
                                    .log().ifError()  // Log errors if they occur
                                    .statusCode(200);

                            songFound = true;
                            break;
                        }
                    }

                    if (!songFound) {
                        System.out.println("Song with title '" + title + "' not found for artist ID: " + artistId);
                    }
                } else {
                    System.out.println("No songs found in the response for artist ID: " + artistId);
                }
            } else if (getArtistSongsResponse.statusCode() == 404) {
                // Log that no songs were found for the artist ID
                System.out.println("No songs found for artist ID: " + artistId);
            } else {
                // Log any other unexpected status codes
                System.out.println("Unexpected response status: " + getArtistSongsResponse.statusCode());
            }
        } catch (Exception e) {
            // Handle exceptions and log the error
            System.out.println("An error occurred while trying to delete the song: " + e.getMessage());
        }
    }












    @Test
    public void testAddUser() {
        deleteUserIfExists("jdoe123");
Response response = given()
                .multiPart("file", new File("src/test/java/com/coms309/roundtrip/mark-zuckerberg-2156-1120.jpg"))
                .formParam("First name", "John")
                .formParam("Last name", "Doe")
                .formParam("Username", "jdoe123")
                .formParam("Email", "jdoe@example.com")
                .formParam("Password", "password123")
                .formParam("User role", "USER")
                .when()
                .post("/users")
                .then()
                .log().all()
                .statusCode(200)
                .body("message", equalTo("User posted."))
        .extract().response();

        String message = response.jsonPath().getString("message");

        assertEquals("User posted.", message);


    }

    @Test
    public void testUpdateUser() {
        Response response  = given()
                .multiPart("file", new File("src/test/java/com/coms309/roundtrip/mark-zuckerberg-2156-1120.jpg"))
                .formParam("First name", "John")
                .formParam("Last name", "Doe")
                .formParam("Username", "jdoe123")
                .formParam("Email", "john.doe@example.com")
                .formParam("Password", "newpassword123")
                .formParam("User role", "ADMIN")
                .when()
                .put("users/email/jdoe@example.com") // Replace 1 with the actual user ID
                .then()
                .statusCode(200)
                .body("message", equalTo("User updated."))
                .extract().response();

        String message = response.jsonPath().getString("message");

        assertEquals("User updated.", message);
    }

    @Test
    public void testPostSong() {
        deleteSongIfExists("Test song", 1L);
        Response response = given()
                .multiPart("file", new File("src/test/java/com/coms309/roundtrip/lazy-day-stylish-futuristic-chill-239287.mp3"))
                .formParam("artistId", "1")
                .formParam("genre", "Pop")
                .formParam("albumId", "1")
                .formParam("title", "Test song")
                .when()
                .post("/songs")
                .then()
                .statusCode(200)
                .body("message", equalTo("Song posted."))
                .extract().response();

        String message = response.jsonPath().getString("message");

        assertEquals("Song posted.", message);

    }

    @Test
    public void testListen() {
        Map<String, Long> payload = new HashMap<>();
        payload.put("userId", 1L);
        payload.put("songId", 22L);

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/listens")
                .then()
                .statusCode(200)
                .body(equalTo("Listen added"));
    }

}
