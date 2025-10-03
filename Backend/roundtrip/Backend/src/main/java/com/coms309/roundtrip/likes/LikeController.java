package com.coms309.roundtrip.likes;

import com.coms309.roundtrip.albums.Albums;
import com.coms309.roundtrip.likes.LikeService;
import com.coms309.roundtrip.likes.Likes;
import com.coms309.roundtrip.songs.SongService;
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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class LikeController {

    @Autowired
    private LikeService likeService;

    @Autowired
    private UserService userService;

    @Autowired
    private SongService songService;

    // List all likes (IDK about this)
    @Operation(summary = "Get all likes", description = "Returns a list of all likes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Likes.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(path="/likes")
    public List<Likes> getAllLikes() {
        return likeService.getAllLikes();
    }

    // Get like by id
    @Operation(summary = "Get Like by ID", description = "Returns a like object by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Like found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Likes.class))),
            @ApiResponse(responseCode = "404", description = "Like not found")
    })
    @GetMapping(path="/likes/{id}")
    public Map<String, Object> getLike(@PathVariable Long id){
        Map<String, Object> response = new HashMap<>();
        Optional<Likes> existLikeOptional = Optional.ofNullable(likeService.getLike(id));
        if(existLikeOptional.isPresent()){
            Likes existLike = existLikeOptional.get();

            response.put("like", existLike);
            response.put("status", "200");
        } else {
            response.put("message", "Like not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }

    // Create new like with User and Song
    @Operation(summary = "Create a new Like", description = "Adds a new like by user and song IDs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Like created successfully"),
            @ApiResponse(responseCode = "409", description = "Like already exists")
    })
    @PostMapping(path = "/likes")
    public Map<String, String> addLike(@RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody( description = "Attributes for new like", required = true, content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"userId\": 10, \"songId\" : 15  }")) ) Map<String, Long> payload){
        Map<String, String> response = new HashMap<>();
        User user = userService.getUser(payload.get("userId"));
        Songs song = songService.getSong(payload.get("songId"));
        Optional<Likes> existLike = likeService.getLikeByUserIdAndSongId(user, song);

        if (existLike.isPresent()){
            response.put("message", "A Like with this User and Song already exists.");
            response.put("status", "409");
        } else {
            Likes like = new Likes();
            like.setSong_id(song);
            like.setUserId(user);
            like.setLikedAt(LocalDate.now());
            likeService.addLike(like);

            response.put("message", "Like posted.");
            response.put("status", "200");
        }

        return response;
    }

    // Delete like
    @Operation(summary = "Delete Like by ID", description = "Deletes a like by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Like deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Like not found")
    })
    @DeleteMapping("/likes/{id}")
    public Map<String, String> deleteLike(@PathVariable long id){
        Map<String, String> response = new HashMap<>();

        Optional<Likes> existLikeOptional = Optional.ofNullable(likeService.getLike(id));
        if(existLikeOptional.isPresent()){
            likeService.deleteLike(id);
            response.put("message", "Like deleted.");
            response.put("status", "200");
        } else {
            response.put("message", "Like not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }

// Get likes by user
@Operation(summary = "Get Likes by User ID", description = "Returns all likes by a specific user")
@ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Likes retrieved successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Likes.class))),
        @ApiResponse(responseCode = "404", description = "User not found")
})
@GetMapping("/likes/user/{userId}")
public Map<String, Object> getLikesByUserId(@PathVariable Long userId){
    Map<String, Object> response = new HashMap<>();
    Optional<User> existUser = Optional.ofNullable(userService.getUser(userId));

    if (existUser.isPresent()){
        User user = existUser.get();
        List<Likes> likes = likeService.getLikesByUser(user);

        response.put("message", likes);
        response.put("status", "409 PIPELINE WORKING pt 3");
    } else {
        response.put("message", "Error");
        response.put("status", "200");
    }

    return response;
}

    // Get likes by artist
    @Operation(summary = "Get Likes by User and Artist", description = "Returns all likes for a user filtered by a specific artist")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Likes retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Likes.class))),
            @ApiResponse(responseCode = "404", description = "User or artist not found")
    })
    @GetMapping("/likes/user/{userId}/artist/{artistId}")
    public Map<String, Object> getLikesByUserAndArtist(@PathVariable Long userId, @PathVariable Long artistId) {
        Map<String, Object> response = new HashMap<>();
        User user = userService.getUser(userId);
        User artist = userService.getUser(artistId);

        if (user != null && artist != null) {
            List<Likes> likes = likeService.getLikesByUserAndArtist(user, artist);
            response.put("likes", likes);
            response.put("status", "200");
        } else {
            response.put("message", "User or artist not found");
            response.put("status", "404");
        }

        return response;
    }

// Get likes by songs (Not necessary)

// Update (also not necessary)

}
