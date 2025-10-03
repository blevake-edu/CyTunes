package com.coms309.roundtrip.following;


import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.persistence.Id;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class FollowingController {

    @Autowired
    private FollowingService followingService;


    @Autowired
    private UserService userService;

    @Operation(summary = "Get all followers of a user by the id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfuly found list of followers"),
            @ApiResponse(responseCode = "404", description = "Followers not found")
    })
    @GetMapping("/followers/{userId}")
    public List<User> getFollowers(@PathVariable Long userId) {
        return followingService.getFollowers(userId);
    }

    @Operation(summary = "Get all followers ids of a user by the id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfuly found list of followers"),
            @ApiResponse(responseCode = "404", description = "Followers not found")
    })
    @GetMapping("/followers/ids/{userId}")
    public List<Long> getFollowerIds(@PathVariable Long userId) {
        return followingService.getFollowerIds(userId);
    }


    @Operation(summary = "Get all followings ids of a user by the id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfuly found list of followed users"),
            @ApiResponse(responseCode = "404", description = "Follows not found")
    })
    @GetMapping("/following/ids/{userId}")
    public List<Long> getFollowingIds(@PathVariable Long userId) {
        return followingService.getFollowingIds(userId);
    }

    @Operation(summary = "Get all following of a user by the id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfuly found list of following"),
            @ApiResponse(responseCode = "404", description = "Followers not found")
    })
    @GetMapping("/following/{userId}")
    public List<User> getFollowing(@PathVariable Long userId) {
        return followingService.getFollowing(userId);
    }


    @Operation(summary = "Follow a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully followed a user"),
        @ApiResponse(responseCode = "404", description = "Could not find user")
    }
    )
    @PostMapping("/follow")
    public Map<String, String> followUser(@RequestBody @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Provide userId and songId", required = true,
            content = @Content(mediaType = "application/json", schema = @Schema(example = "{ \"followerId\": 1, \"followingId\": 2 }"))
    )Map<String, Long> payload){
        Map<String, String> response = new HashMap<>();

        Optional<User> existFollower = Optional.ofNullable(userService.getUser(payload.get("followerId")));
        Optional<User> existFollowing = Optional.ofNullable(userService.getUser(payload.get("followingId")));

        if (existFollower.isPresent() && existFollowing.isPresent()){
            Following follow = new Following();
            follow.setFollower(existFollower.get());
            follow.setFollowing(existFollowing.get());

            followingService.addFollow(follow);

            response.put("message", "Follow successful");
            return response;

        }
        response.put("message", "Invalid follow");
        return response;

    }

    @Operation(summary = "Delete a follow with its id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @DeleteMapping("/follow/{id}")
    public Map<String, String> deleteFollow(@PathVariable Long id){
        Map<String, String> response = new HashMap<>();

        Optional<Following> existFollow = Optional.ofNullable(followingService.getFollow(id));
        if(existFollow.isPresent()){
            followingService.deleteFollow(id);
            response.put("message", "Follow deleted.");
            response.put("status", "200");
        } else {
            response.put("message", "Follow not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }






}
