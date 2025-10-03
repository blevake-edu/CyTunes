package com.coms309.roundtrip.songs;

import com.coms309.roundtrip.albums.AlbumController;
import com.coms309.roundtrip.albums.AlbumService;
import com.coms309.roundtrip.albums.Albums;
import com.coms309.roundtrip.notifications.NotificationService;
import com.coms309.roundtrip.playlists.PlaylistService;
import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class SongController {

    @Autowired
    private SongService songService;

    @Autowired
    private AlbumService albumService;

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;



    // List all songs
    @Operation(summary = "Get all songs", description = "Returns all of the songs in the database.")
    @GetMapping(path="/songs")
    public List<Songs> getAllSongs() {
        return songService.getAllSongs();
    }

    // Get song by id
    @Operation(summary = "Get the details of a specifc song", description = "Returns the JSON properties of a song by its songId.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found song",
            content = @Content(mediaType = "application/json",  schema = @Schema(implementation = Songs.class))),
            @ApiResponse(responseCode = "404", description = "Song not found with that songId.")
    })
    @GetMapping(path="/songs/{id}")
    public Map<String, Object> getSong(@PathVariable Long id){
        Map<String, Object> response = new HashMap<>();
        Optional<Songs> existSongOptional = Optional.ofNullable(songService.getSong(id));
        if(existSongOptional.isPresent()){
            Songs existSong = existSongOptional.get();

            response.put("song", existSong);
            response.put("status", "200");
        } else {
            response.put("message", "Song not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }

    @Operation(summary = "Get all the genres associated with songs", description = "Returns a list of all the genres in the database")
    @GetMapping(path="/songs/genres")
    public List<String> getAllGenres(){
        return songService.findAllGenres();
    }


    @Operation(summary = "Returns the binary data (mp3) of a song", description = "Provided a songId, this method will return the mp3 file of that song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully returned the song data",
                    content = @Content(mediaType = "application/octet-stream")),
            @ApiResponse(responseCode = "400", description = "Invalid song ID",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "Song not found",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/songs/{songId}/data")
    public ResponseEntity<byte[]> getSongData(@PathVariable Long songId) {
        Songs song = songService.getSong(songId);
        byte[] songData = song.getSongdata();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", song.getFilePath());
        return new ResponseEntity<>(songData, headers, HttpStatus.OK);
    }


    // Get songs within an album
    @Operation(summary = "Get all the songs within an album", description = "Returns a list of the songs in an album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found album with songs",
            content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "No album found with that id or no songs on that album")
    })
    @GetMapping("/albums/{albumId}/songs")
    public Map<String, Object> getSongsByAlbumId(@PathVariable Long albumId) {
        Map<String, Object> response = new HashMap<>();
        Albums album = albumService.getAlbum(albumId);

        if (album != null) {

            Optional<List<Songs>> existSongsOptional = Optional.ofNullable(songService.getSongsByAlbumId(album));
            if (existSongsOptional.isPresent() && !existSongsOptional.get().isEmpty()) {
                List<Songs> existSongs = existSongsOptional.get();

                response.put("song", existSongs);
                response.put("status", "200");
            } else {
                response.put("message", "Songs not found with album id: " + albumId);
                response.put("status", "404");
            }
        } else {
            response.put("message", "Album not found with id: " + albumId);
            response.put("status", "404");
        }
        return response;
    }

    // Get songs by artist
    @Operation(summary = "Get all the songs by an artist", description = "Returns a list of the songs by an artist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found artist with songs",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404", description = "No songs found with that artistId or no songs by that artist.")
    })
    @GetMapping("/artist/{artistId}/songs")
    public Map<String, Object> getSongsByArtistId(@PathVariable Long artistId) {
        Map<String, Object> response = new HashMap<>();
        User artist = userService.getUser(artistId);

        if (artist != null) {

            Optional<List<Songs>> existSongsOptional = Optional.ofNullable(songService.getSongsByUser(artist));
            if (existSongsOptional.isPresent() && !existSongsOptional.get().isEmpty()) {
                List<Songs> existSongs = existSongsOptional.get();

                response.put("song", existSongs);
                response.put("status", "200");
            } else {
                response.put("message", "Songs not found with artist (user) id: " + artistId);
                response.put("status", "404");
            }
        } else {
            response.put("message", "User not found with id: " + artistId);
            response.put("status", "404");
        }
        return response;
    }


    @Operation( summary = "Add a new song", description = "Creates a new song and returns a confirmation message" )
    @ApiResponses(value =
            { @ApiResponse(responseCode = "200", description = "Song posted.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "404", description = "Artist or Album not found.", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "409", description = "Song with this title and artist already exists.", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "500", description = "File upload failed", content = @Content(mediaType = "application/json")) })
    @PostMapping(path = "/songs", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public Map<String, String> addSong(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("artistId") Long artistId,
            @RequestParam("genre") String genre,
            @RequestParam(value = "uploadDate", required = false) LocalDate uploadDate,
            @RequestParam("albumId") Long albumId) {
        Map<String, String> response = new HashMap<>();

        User artist = userService.getUser(artistId);
        Albums album = albumService.getAlbum(albumId);

        if (artist == null || album == null) {
            response.put("message", "Artist or Album not found.");
            response.put("status", "404");
            return response;
        }
        if (uploadDate == null) { uploadDate = LocalDate.now();}

        Optional<Songs> existSong = Optional.ofNullable(songService.getSongByTitleAndArtist(title, artist));
        if (existSong.isPresent()) {
            response.put("message", "Song with this title and artist already exists.");
            response.put("status", "409");
        } else {
            try {
                Songs song = new Songs(title, artist, genre, album, uploadDate, file.getOriginalFilename(), file.getBytes());
                songService.addSong(song);
                notificationService.notifyFollowersAboutNewSong(artistId, title);
                response.put("message", "Song posted.");
                response.put("status", "200");
            } catch (IOException e) {
                response.put("message", "File upload failed: " + e.getMessage());
                response.put("status", "500");
            }
        }

        return response;
    }

    // Update song
    @Operation( summary = "Update an existing song (title only)", description = "Updates a song's details and returns a confirmation message")
    @ApiResponses(value =
            { @ApiResponse(responseCode = "200", description = "Song updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "404", description = "Song not found", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    @PutMapping("/songs/{id}")
    public Map<String, String> updateSong(@PathVariable long id, @RequestBody Songs request){
        Map<String, String> response = new HashMap<>();

        Optional<Songs> existSongOptional = Optional.ofNullable(songService.getSong(id));

        if(existSongOptional.isPresent()){
            Songs existSong = existSongOptional.get();

            existSong.setTitle(request.getTitle());
            //existSong.setArtistId(request.getArtistId());
            //existSong.setGenre(request.getGenre());
            //existSong.setAlbumId(request.getAlbumId());
            //existSong.setUploadDate(request.getUploadDate());
            //existSong.setFilePath(request.getFilePath());


            songService.addSong(existSong);

            response.put("message", "Song updated.");
            response.put("status", "200");
        } else {
            response.put("message", "Song not found with id: " + id);
            response.put("status", "404");
        }

        return response;
    }

    @Operation( summary = "Delete an existing song", description = "Deletes a song by its ID and returns a confirmation message" )
    @ApiResponses(value =
            { @ApiResponse(responseCode = "200", description = "Song deleted successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "404", description = "Song not found", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    // Delete song
    @DeleteMapping("/songs/{id}")
    public Map<String, String> deleteSong(@PathVariable long id){
        Map<String, String> response = new HashMap<>();

        Optional<Songs> existSongOptional = Optional.ofNullable(songService.getSong(id));
        if(existSongOptional.isPresent()){
            songService.deleteSong(id);
            response.put("message", "Song deleted.");
            response.put("status", "200");
        } else {
            response.put("message", "Song not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }

    // Search Feature
    // Could also add a liked search feature

    @Operation(summary = "Search for songs", description = "Searches for songs based on several variables")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of songs",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Songs.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "500", description = "Internal Server Error")
    })
    @GetMapping("/songs/search")
    public List<Songs> searchSongs(
            @Parameter(description = "Title of song",example = "Billie Jean")
            @RequestParam(required = false) String title,
            @Parameter(description = "Album title", example = "Thriller")
            @RequestParam(required = false) String album,
            @Parameter(description = "Artist name (username)", example = "mjackson")
            @RequestParam(required = false) String artist,
            @Parameter(description = "Genre of song", example = "Pop")
            @RequestParam(required = false) String genre,
            @Parameter(description = "Release year", example = "2024")
            @RequestParam(required = false) Integer year,
            @Parameter(description = "Release month", example = "11")
            @RequestParam(required = false) Integer month,
            @Parameter(description = "Release day", example = "14")
            @RequestParam(required = false) Integer day,
            @Parameter(description = "Full release date", example = "2024-11-14" )
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate releaseDate
    ) {
        return songService.searchSongs(title, album, artist, genre, year, month, day, releaseDate);
    }
}


