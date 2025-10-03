package com.coms309.roundtrip.listens;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/listens")
public class ListenController {

    @Autowired
    private ListenService listenService;

    @Operation(summary = "Add a listen", description = "Record a listen for a specific user and song")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listen added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<String> addListen(@RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Provide userId and songId", required = true,
            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"userId\": 1, \"songId\": 2 }"))
    ) Map<String, Long> payload) {
        listenService.addListen(payload.get("userId"), payload.get("songId"));
        return new ResponseEntity<>("Listen added", HttpStatus.OK);
    }
    /*
    public ResponseEntity<String> addListen(@RequestBody Map<String, Long> payload) {
        listenService.addListen(payload.get("userId"), payload.get("songId"));
        return new ResponseEntity<>("Listen added", HttpStatus.OK);
    }
     */

    @Operation(summary = "Get listens per song by user", description = "Retrieve listen counts for each song listened to by a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved listen counts", content = @Content(schema = @Schema(implementation = UserSongListenCount.class))),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/user/{userId}")
    public List<UserSongListenCount> getUserSongListenCount(@PathVariable Long userId) {
        return listenService.getUserSongListenCount(userId);
    }

    @Operation(summary = "Get listen counts for artist's songs", description = "Retrieve listen counts for all songs by a specific artist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved listen counts", content = @Content(schema = @Schema(implementation = SongListenCount.class))),
            @ApiResponse(responseCode = "404", description = "Artist not found")
    })
    @GetMapping("/artist/{artistId}")
    public List<SongListenCount> getSongListenCountByArtist(@PathVariable Long artistId) {
        return listenService.getSongListenCountByArtist(artistId);
    }

    @Operation(summary = "Get listen count for a specific song by user", description = "Retrieve the number of times a user listened to a specific song")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved listen count", content = @Content(schema = @Schema(implementation = Long.class))),
            @ApiResponse(responseCode = "404", description = "User or song not found")
    })
    @GetMapping("/user/{userId}/song/{songId}") public ResponseEntity<Long> getUserSongListens(@PathVariable Long userId, @PathVariable Long songId) {
        Long listenCount = listenService.getUserSongListens(userId, songId);
        return new ResponseEntity<>(listenCount, HttpStatus.OK);
    }

    @Operation(summary = "Get listen date for a specific listen", description = "Retrieve the date when a specific listen occurred")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved listen date", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "404", description = "Listen record not found")
    })
    @GetMapping("/{listenId}/date")
    public ResponseEntity<String> getListenDate(@PathVariable Long listenId, @RequestParam(required = false, defaultValue = "full") String format) {
        LocalDateTime listenDate = listenService.getListenDateById(listenId);
        if (listenDate == null) {
            return new ResponseEntity<>("Listen record not found", HttpStatus.NOT_FOUND);
        }
        String formattedDate;
        switch (format.toLowerCase()) {
            case "day":
                formattedDate = String.valueOf(listenDate.getDayOfMonth());
                break;
            case "month":
                formattedDate = String.valueOf(listenDate.getMonthValue());
                break;
            case "year":
                formattedDate = String.valueOf(listenDate.getYear());
                break;
            default:
                formattedDate = listenDate.toString();
        }
        return new ResponseEntity<>(formattedDate, HttpStatus.OK);
    }

    @Operation(summary = "List listen IDs for a user", description = "Retrieve all listen IDs associated with a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved listen IDs", content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "404", description = "User not found or no listens available")
    })
    @GetMapping("/user/{userId}/listens")
    public ResponseEntity<List<Long>> getListenIdsForUser(@PathVariable Long userId) {
        List<Long> listenIds = listenService.getListenIdsByUserId(userId);
        if (listenIds == null || listenIds.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(listenIds, HttpStatus.OK);
    }

}