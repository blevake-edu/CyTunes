package com.coms309.roundtrip.albums;

import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class AlbumController {

    //Testing pipeline
    @Autowired
    private AlbumService albumService;

    @Autowired
    private UserService userService;

    // List all albums
    @Operation(summary = "Get all albums", description = "Retrieve a list of all available albums")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list of albums"),
    })
    @GetMapping(path="/albums")
    public List<Albums> getAllAlbums() {
        return albumService.getAllAlbums();
    }

    // Get album by id
    @Operation(summary = "Get album by ID", description = "Retrieve an album by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album found", content = @Content(schema = @Schema(implementation = Albums.class))),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @GetMapping(path="/albums/{id}")
    public Map<String, Object> getAlbum(@PathVariable Long id){
        Map<String, Object> response = new HashMap<>();
        Optional<Albums> existAlbumOptional = Optional.ofNullable(albumService.getAlbum(id));
        if(existAlbumOptional.isPresent()){
            Albums existAlbum = existAlbumOptional.get();

            response.put("album", existAlbum);
            response.put("status", "200");
        } else {
            response.put("message", "Album not found w/ id: " + id);
            response.put("status", "404");
        }
        return response;
    }

    // Get albums by artist
    @Operation(summary = "Get albums by artist", description = "Retrieve all albums created by a specific artist (user)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Albums found"),
            @ApiResponse(responseCode = "404", description = "Artist or albums not found")
    })
    @GetMapping("/artist/{artistId}/albums")
    public Map<String, Object> getAlbumsByArtistId(@PathVariable Long artistId) {
        Map<String, Object> response = new HashMap<>();
        User artist = userService.getUser(artistId);

        if (artist != null) {

            Optional<List<Albums>> existAlbumsOptional = Optional.ofNullable(albumService.getAlbumsByCreator(artist));
            if (existAlbumsOptional.isPresent() && !existAlbumsOptional.get().isEmpty()) {
                List<Albums> existAlbums = existAlbumsOptional.get();

                response.put("albums:", existAlbums);
                response.put("status", "200");
            } else {
                response.put("message", "Albums not found with artist (user) id: " + artistId);
                response.put("status", "404");
            }
        } else {
            response.put("message", "User not found with id: " + artistId);
            response.put("status", "404");
        }
        return response;
    }


    // Create new album with Title and Creator
    // idiot code
    @Operation(summary = "Create a new album", description = "Add a new album with a title, creator, and release date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album created successfully"),
            @ApiResponse(responseCode = "409", description = "Album with this title and creator already exists")
    })
    @PostMapping(path = "/albums")
    public Map<String, String> addAlbum(@RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody( description = "Attributes for new album", required = true, content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"title\": \"Elvis Hits\", \"creator\" : { \"id\": 15 }, \"releaseDate\": \"1997/10/30\" }")) ) Albums album) {
        Map<String, String> response = new HashMap<>();

        Optional<Albums> existAlbum = albumService.getAlbumByTitleAndCreator(album.getTitle(), album.getCreator());

        if (existAlbum.isPresent()){
            response.put("message", "Album with this title and creator already exists.");
            response.put("status", "409");
        } else {
            albumService.addAlbum(album);

            response.put("message", "Album posted.");
            response.put("status", "200");
        }

        return response;
    }


    // Update album
    @Operation(summary = "Update album by ID", description = "Update an existing album's details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album updated successfully"),
            @ApiResponse(responseCode = "404", description = "Album not found with the given ID")
    })
    @PutMapping("/albums/{id}")
    public Map<String, String> updateAlbum(@PathVariable long id,
                                           @io.swagger.v3.oas.annotations.parameters.RequestBody( description = "Updated album details", required = true,
                                                   content = @Content(mediaType = "application/json", schema = @Schema(implementation = Albums.class))) @RequestBody Albums request) {
        Map<String, String> response = new HashMap<>();

        Optional<Albums> existAlbumOptional = Optional.ofNullable(albumService.getAlbum(id));

        if(existAlbumOptional.isPresent()){
            Albums existAlbum = existAlbumOptional.get();

            existAlbum.setTitle(request.getTitle());
//            existAlbum.setCreator(request.getCreator());
//            existAlbum.setReleaseDate(request.getReleaseDate());;

            albumService.addAlbum(existAlbum);

            response.put("message", "Album updated.");
            response.put("status", "200");
        } else {
            response.put("message", "Album not found with id: " + id);
            response.put("status", "404");
        }

        return response;
    }

    /// Delete album
    @Operation(summary = "Delete album by ID", description = "Remove an album from the database")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Album not found with the given ID")
    })
    @DeleteMapping("/albums/{id}")
    public Map<String, String> deleteAlbum(@PathVariable long id) {
        Map<String, String> response = new HashMap<>();

        Optional<Albums> existAlbumOptional = Optional.ofNullable(albumService.getAlbum(id));
        if(existAlbumOptional.isPresent()){
            albumService.deleteAlbum(id);
            response.put("message", "Album deleted.");
            response.put("status", "200");
        } else {
            response.put("message", "Album not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }

}

