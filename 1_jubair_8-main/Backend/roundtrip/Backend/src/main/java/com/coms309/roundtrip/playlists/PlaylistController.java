package com.coms309.roundtrip.playlists;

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
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private UserService userService;

    // List all playlists
    @Operation(summary = "Get all Playlists", description = "Returns list of all playlists.")
    @GetMapping(path="/playlists")
    public List<Playlists> getAllPlaylists() {
        return playlistService.getAllPlaylists();
    }


    //List all shared playlists
    @Operation(summary = "Get all shared playlists", description = "Return list of all playlists that are shared.")
    @GetMapping(path="/playlists/shared")
    public List<Playlists> getAllPlaylistsShared() {return playlistService.getAllSharedPlaylists();}

    // Get playlist by id
    @Operation(summary = "Get the details of a specific playlist", description = "Returns the playlist with the associated id.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found playlist",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Playlists.class))
            ),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @GetMapping(path="/playlists/{id}")
    public Map<String, Object> getPlaylist(@PathVariable Long id){
        Map<String, Object> response = new HashMap<>();
        Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(id));
        if(existPlaylistOptional.isPresent()){
            Playlists existPlaylist = existPlaylistOptional.get();

            response.put("playlist", existPlaylist);
            response.put("status", "200");
        } else {
            response.put("message", "Playlist not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }


    // Create new playlist with name and owner
    @Operation(summary = "Create a new playlist", description = "Creates a new playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "409", description = "Playlist with title and owner already exist")
    })
    @PostMapping(path = "/playlists")
    public Map<String, String> addPlaylist(@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Attributes for new playlist",
            required = true, content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"name\": \"Playlist Test\", \"owner\": { \"id\": 1 }, \"shared\": false }")))
                                               @RequestBody Playlists playlist){
        Map<String, String> response = new HashMap<>();

        Optional<Playlists> existPlaylist = playlistService.getPlaylistByNameAndOwner(playlist.getName(), playlist.getOwner());

        if (existPlaylist.isPresent()){
            response.put("message", "Playlist with this title and owner already exists.");
            response.put("status", "409");
        } else {
            playlistService.addPlaylist(playlist);

            response.put("message", "Playlist posted.");
            response.put("status", "200");
        }

        return response;
    }

    // Update playlist
    @Operation(summary = "Update a playlist", description = "Updates a playlist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Playlist not found")
    })
    @PutMapping("/playlists/{id}")
    public Map<String, String> updatePlaylist(@PathVariable long id,
                                              @io.swagger.v3.oas.annotations.parameters.RequestBody( description = "Details of the playlist to be updated", required = true,
            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"name\": \"Playlist Test\", \"owner\": { \"id\": 1 }, \"shared\": false }")) ) @RequestBody Playlists request){
        Map<String, String> response = new HashMap<>();

        Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(id));

        if(existPlaylistOptional.isPresent()){
            Playlists existPlaylist = existPlaylistOptional.get();

            existPlaylist.setName(request.getName());
            existPlaylist.setOwner(request.getOwner());
            existPlaylist.setShared(request.getShared());;

            playlistService.addPlaylist(existPlaylist);

            response.put("message", "Playlist updated.");
            response.put("status", "200");
        } else {
            response.put("message", "Playlist not found with id: " + id);
            response.put("status", "404");
        }

        return response;
    }


    @Operation( summary = "Share an existing playlist", description = "Shares a playlist by setting its shared status to true and associating it with a user." )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Playlist shared successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Playlist not found", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    @PutMapping("/playlists/shared/{userId}/{playlistId}")
    public Map<String, String> sharePlaylist(@PathVariable Long userId, @PathVariable Long playlistId){
        Map<String, String> response = new HashMap<>();

        Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(playlistId));

        if(existPlaylistOptional.isPresent()){
            Playlists existPlaylist = existPlaylistOptional.get();

            existPlaylist.setShared(true);


            playlistService.addSharedPlaylist(playlistId, userId);

            response.put("message", "Playlist shared.");
            response.put("status", "200");
        } else {
            response.put("message", "Playlist not found with id: " + playlistId);
            response.put("status", "404");
        }

        return response;
    }


    /**
     *
     * @param playlistId
     * @param shared
     * @return
     */
    @Operation( summary = "Update the shared status of a playlist", description = "Updates the shared status of a playlist by its ID and returns a confirmation message")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Share status updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Playlist or User not found", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    @PutMapping("playlists/update/{playlistId}")
    public Map<String, String> updateSharedStatus(
                                                  @PathVariable Long playlistId,
                                                  @RequestParam Boolean shared
                                                ) {
        Map<String, String> response = new HashMap<>();

        Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(playlistId));
        Long userId = existPlaylistOptional.get().getOwner().getId();
        Optional<User> existUserOptional = Optional.ofNullable(userService.getUser(userId));
        if(existPlaylistOptional.isPresent()){
            if(existUserOptional.isPresent()){
                playlistService.updateSharedStatus(playlistId, userId, shared);
                response.put("message", "Share status updated.");
                response.put("status", "200");
            } else {
                response.put("message", "User not found with id: " + userId);
                response.put("status", "404");
            }
        } else {
            response.put("message", "Playlist not found with id" + playlistId);
            response.put("status", "404");
        }
        return response;
    }

    // Delete playlist
    @Operation( summary = "Delete an existing playlist", description = "Deletes a playlist by its ID and returns a confirmation message" )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Playlist deleted successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Playlist not found", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    @DeleteMapping("/playlists/{id}")
    public Map<String, String> deletePlaylist(@PathVariable long id){
        Map<String, String> response = new HashMap<>();

        Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(id));
        if(existPlaylistOptional.isPresent()){
            playlistService.deletePlaylist(id);
            response.put("message", "Playlist deleted.");
            response.put("status", "200");
        } else {
            response.put("message", "Playlist not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }
    
}
