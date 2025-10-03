package com.coms309.roundtrip.playlistsongs;

import com.coms309.roundtrip.playlists.PlaylistService;
import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.songs.SongService;
import com.coms309.roundtrip.songs.Songs;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/playlistsongs")
public class PlaylistSongsController {

    @Autowired
    private PlaylistSongsService psongService;

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private SongService songService;

    @Operation(summary = "Get all the songs on a specific playlist", description = "Returns a list of songs on the playlist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found songs on the playlist",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Songs.class))),
            @ApiResponse(responseCode = "404", description = "Playlist not found")
    })
    @GetMapping("/playlist/{playlistId}")
    public Map<String, Object> getSongsByPlaylist(@PathVariable Long playlistId){
        Map<String, Object> response = new HashMap<>();
        Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(playlistId));
        if(existPlaylistOptional.isPresent()){
            Playlists existPlaylist = existPlaylistOptional.get();
            List<PlaylistSongs> playlistSongs = psongService.getSongsByPlaylist(existPlaylist);
            List<Songs> songs = playlistSongs.stream().map(PlaylistSongs::getSong).collect(Collectors.toList());
            response.put("playlist", songs);
            response.put("status", "200");
        } else {
            response.put("message", "Playlist not found with id: " + playlistId);
            response.put("status", "404");
        }
        return response;
    }

    //FOR ADMIN USE ONLY
    @Operation(summary = "Gets all the playlists that contain a certain song", description = "More for artist or admin use, but you can see a list of playlists that contain a certain song")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found playlists with song",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Playlists.class))),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @GetMapping("/song/{songId}")
    public Map<String, Object> getPlaylistsBySong(@PathVariable Long songId) {
        Map<String, Object> response = new HashMap<>();
        Optional<Songs> existSongOptional = Optional.ofNullable(songService.getSong(songId));
        if (existSongOptional.isPresent()) {
            Songs existSong = existSongOptional.get();
            List<PlaylistSongs> playlistSongs = psongService.getPlaylistsBySong(existSong);
            List<Playlists> playlists = playlistSongs.stream()
                    .map(PlaylistSongs::getPlaylist)
                    .collect(Collectors.toList());
            response.put("playlists", playlists);
            response.put("status", "200");
        } else {
            response.put("message", "Song not found with id: " + songId);
            response.put("status", "404");
        }
        return response;
    }

    @Operation(summary = "Deletes a song from playlist", description = "Given a playlist, delete a certain song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Song or playlist not found")
    })
    @DeleteMapping("/playlist/{playlistId}/song/{songId}")
    public Map<String, Object> removeSongFromPlaylist(@PathVariable Long playlistId, @PathVariable Long songId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(playlistId));
            Optional<Songs> existSongOptional = Optional.ofNullable(songService.getSong(songId));
            if (existPlaylistOptional.isPresent() && existSongOptional.isPresent()) {
                Playlists existPlaylist = existPlaylistOptional.get();
                Songs existSong = existSongOptional.get();
                boolean result = psongService.removeSongFromPlaylist(existPlaylist, existSong);
                if (result) {
                    response.put("message", "Song removed from playlist successfully.");
                    response.put("status", "200");

                } else {
                    response.put("message", "Song or Playlist not found.");
                    response.put("status", "404");

                }
            } else {
                response.put("message", "Song or Playlist not found.");
                response.put("status", "404");

            }
        } catch (Exception e) {
            response.put("message", "Internal server error: " + e.getMessage());
            response.put("status", "500");

        }
        return response;
    }



    @Operation(summary = "Add a song to a playlist", description = "Adds a song to a playlist by providing the playlist ID and song ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Successfully added song to playlist", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PlaylistSongs.class))),
            @ApiResponse(responseCode = "404", description = "Playlist or song not found", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    @PostMapping("/playlist/{playlistId}")
    public Map<String, Object> addSongToPlaylist(@PathVariable Long playlistId,
                                                 @io.swagger.v3.oas.annotations.parameters.RequestBody( description = "Payload containing the song ID", required = true, content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"songId\": 23 }"))) @RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<Playlists> existPlaylistOptional = Optional.ofNullable(playlistService.getPlaylist(playlistId));
            if (existPlaylistOptional.isPresent()) {
                Playlists existPlaylist = existPlaylistOptional.get();
                Long songId = ((Number) payload.get("songId")).longValue();
                Optional<Songs> existSongOptional = Optional.ofNullable(songService.getSong(songId));

                if (existSongOptional.isPresent()) {
                    Songs existSong = existSongOptional.get();
                    PlaylistSongs playlistSong = new PlaylistSongs();
                    playlistSong.setPlaylist(existPlaylist);
                    playlistSong.setSong(existSong);
                    // Parse the date

                    playlistSong.setAddedAt(LocalDate.now());


                    PlaylistSongs createdPlaylistSong = psongService.addSongToPlaylist(playlistSong);

                    response.put("playlistSong", createdPlaylistSong);
                    response.put("status", "201");
                } else {
                    response.put("message", "Song not found with id: " + songId);
                    response.put("status", "404");

                }
            } else {
                response.put("message", "Playlist not found with id: " + playlistId);
                response.put("status", "404");

            }
        } catch (Exception e) {
            response.put("message", "Internal server error: " + e.getMessage());
            response.put("status", "500");
        }
        return response;
    }

    @Operation(summary = "Update the date a song was added to a playlist", description = "Updates the 'addedAt' field for a song in a playlist by providing the playlist ID, song ID, and the new date.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully updated the 'addedAt' field", content = @Content(mediaType = "application/json", schema = @Schema(implementation = PlaylistSongs.class))),
            @ApiResponse(responseCode = "404", description = "Song or Playlist not found", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json")) })
    @PutMapping("/playlist/{playlistId}/song/{songId}")
    public Map<String, Object> updateAddedAt(@PathVariable Long playlistId, @PathVariable Long songId,
                                             @io.swagger.v3.oas.annotations.parameters.RequestBody( description = "Payload containing the new 'addedAt' date", required = true, content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"addedAt\": \"2023/01/15\" }")) )@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<PlaylistSongs> playlistSongOptional = psongService.findByPlaylistIdAndSongId(playlistId, songId);
            if (playlistSongOptional.isPresent()) {
                PlaylistSongs playlistSong = playlistSongOptional.get();
                String addedAtString = (String) payload.get("addedAt");
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
                LocalDate addedAt = LocalDate.parse(addedAtString, formatter);
                playlistSong.setAddedAt(addedAt);
                psongService.addSongToPlaylist(playlistSong);

                response.put("playlistSong", playlistSong);
                response.put("status", "200");

            } else {
                response.put("message", "Song or Playlist not found.");
                response.put("status", "404");

            }
        } catch (Exception e) {
            response.put("message", "Internal server error: " + e.getMessage());
            response.put("status", "500");

        }
        return response;
    }
}
