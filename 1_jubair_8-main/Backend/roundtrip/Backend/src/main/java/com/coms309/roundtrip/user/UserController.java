package com.coms309.roundtrip.user;

import com.coms309.roundtrip.songs.Songs;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class UserController {

    @Autowired
    private UserService userService;



    @Operation(summary = "Get all users", description = "Returns List of all users.")
    @GetMapping(path="/users")
    public List<User> getAllUser(){
        return userService.getAllUsers();
    }

    @Operation(summary = "Get details of specific user", description = "Returns the details of a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found user",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))
            ),
            @ApiResponse(responseCode = "400", description = "Not found")
    })
    @GetMapping(path="/users/{id}")
    public Map<String, Object> getUser(@PathVariable Long id){
        Map<String, Object> response = new HashMap<>();
        Optional<User> existUserOptional = Optional.ofNullable(userService.getUser(id));
        if(existUserOptional.isPresent()){
            User existUser = existUserOptional.get();

            response.put("user", existUser);
            response.put("status", "200");
        }else {
            response.put("message", "User not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }

    @Operation(summary = "Get user by email", description = "Returns a user by their email address")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "User not found with that email")
    })
    @GetMapping(path="/users/email/{email}")
    public Map<String, Object> getUserByEmail(@PathVariable String email){
        Map<String, Object> response = new HashMap<>();
        Optional<User> existUserOptional = Optional.ofNullable(userService.getUserByEmail(email));
        if(existUserOptional.isPresent()){
            User existUser = existUserOptional.get();

            response.put("user", existUser);
            response.put("status", "200");
        } else {
            response.put("message", "User not found with email: " + email);
            response.put("status", "404");
        }
        return response;
    }

    @Operation(summary = "Get user by username", description = "Returns a user by their username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "User not found with that username")
    })
    @GetMapping(path="/users/username/{username}")
    public Map<String, Object> getUserByUsername(@PathVariable String username){
        Map<String, Object> response = new HashMap<>();
        Optional<User> existUserOptional = Optional.ofNullable(userService.getUserByUsername(username));
        if(existUserOptional.isPresent()){
            User existUser = existUserOptional.get();

            response.put("user", existUser);
            response.put("status", "200");
        } else {
            response.put("message", "User not found with username: " + username);
            response.put("status", "404");
        }
        return response;
    }

    @Operation(summary = "Returns the binary data (pic) of a user", description = "Provided a userId, this method will return the profile pic of that user.")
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
    @GetMapping("/users/{userId}/pic")
    public ResponseEntity<byte[]> getUserPic(@PathVariable Long userId) {
        User user = userService.getUser(userId);
        byte[] picture = user.getProfilePic();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", user.getFilePath());
        return new ResponseEntity<>(picture, headers, HttpStatus.OK);
    }

    @Operation(summary = "Add a new user", description = "Creates a new user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "409", description = "Email/username in use"),
            @ApiResponse(responseCode = "500", description = "File upload failed", content = @Content(mediaType = "application/json"))
    })
    @PostMapping(path = "/users", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public Map<String, String> addUser(
            @RequestParam("file")MultipartFile file,
            @RequestParam("First name") String firstname,
            @RequestParam("Last name") String lastname,
            @RequestParam("Username") String username,
            @RequestParam("Email") String email,
            @RequestParam("Password") String password,
            @RequestParam("User role") UserRole role
            ) throws IOException {
        Map<String, String> response = new HashMap<>();

        Optional<User> existUser = Optional.ofNullable(userService.getUserByEmail(email));
        Optional<User> existUser2 = Optional.ofNullable(userService.getUserByUsername(username));

        if (existUser.isPresent()){
            response.put("message", "Email in use.");
            response.put("status", "409");
        } else if (existUser2.isPresent()) {
            response.put("message", "username in use");
            response.put("status", "409");
        } else {
            User user = new User(firstname, lastname, username, email, password, role, file.getBytes(), file.getOriginalFilename());
            userService.addUser(user);

            response.put("message", "User posted.");
            response.put("status", "200");
        }

        return response;
    }

    @Operation(summary = "Update a user", description = "Updates a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "500", description = "File upload failed")
    })
    @PutMapping(path = "/users/{id}", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public Map<String, String> updateUser(
            @PathVariable Long id,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "First name", required = false) String firstname,
            @RequestParam(value = "Last name", required = false) String lastname,
            @RequestParam(value = "Username", required = false) String username,
            @RequestParam(value = "Email", required = false) String email,
            @RequestParam(value = "Password", required = false) String password,
            @RequestParam(value = "User role", required = false) UserRole role) throws IOException {

        Map<String, String> response = new HashMap<>();

        Optional<User> userOptional = Optional.ofNullable(userService.getUser(id));

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (firstname != null) {
                user.setFirstname(firstname);
            }
            if (lastname != null) {
                user.setLastname(lastname);
            }
            if (username != null) {
                user.setUsername(username);
            }
            if (email != null) {
                user.setEmail(email);
            }
            if (password != null) {
                user.setPassword(password);
            }
            if (role != null) {
                user.setUserRole(role);
            }
            if (file != null && !file.isEmpty()) {
                user.setProfilePic(file.getBytes());
                user.setFilePath(file.getOriginalFilename());
            }

            userService.addUser(user);

            response.put("message", "User updated.");
            response.put("status", "200");
        } else {
            response.put("message", "User not found.");
            response.put("status", "404");
        }

        return response;
    }


    @Operation(summary = "Update a user by email", description = "Updates a user by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "User not found with that email"),
            @ApiResponse(responseCode = "500", description = "File upload failed")
    })
    @PutMapping("/users/email/{emailPath}")
    public Map<String, String> updateUserWithEmail(
            @PathVariable String emailPath,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "First name", required = false) String firstname,
            @RequestParam(value = "Last name", required = false) String lastname,
            @RequestParam(value = "Username", required = false) String username,
            @RequestParam(value = "Email", required = false) String email,
            @RequestParam(value = "Password", required = false) String password,
            @RequestParam(value = "User role", required = false) UserRole role) throws IOException {
        Map<String, String> response = new HashMap<>();

        Optional<User> userOptional = Optional.ofNullable(userService.getUserByEmail(emailPath));

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            if (firstname != null) {
                user.setFirstname(firstname);
            }
            if (lastname != null) {
                user.setLastname(lastname);
            }
            if (username != null) {
                user.setUsername(username);
            }
            if (email != null) {
                user.setEmail(email);
            }
            if (password != null) {
                user.setPassword(password);
            }
            if (role != null) {
                user.setUserRole(role);
            }
            if (file != null && !file.isEmpty()) {
                user.setProfilePic(file.getBytes());
                user.setFilePath(file.getOriginalFilename());
            }

            userService.addUser(user);

            response.put("message", "User updated.");
            response.put("status", "200");
        } else {
            response.put("message", "User not found.");
            response.put("status", "404");
        }
        return response;
    }

    @Operation(summary = "Delete a user", description = "Delete user by id of user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "User not found with that id")
    })
    @DeleteMapping("/users/{id}")
    public Map<String, String> deleteUser(@PathVariable long id){
        Map<String, String> response = new HashMap<>();

        Optional<User> existUserOptional = Optional.ofNullable(userService.getUser(id));
        if(existUserOptional.isPresent()){
            userService.deleteUser(id);
            response.put("message", "User deleted.");
            response.put("status", "200");
        } else {
            response.put("message", "User not found with id: " + id);
            response.put("status", "404");
        }
        return response;
    }
}
