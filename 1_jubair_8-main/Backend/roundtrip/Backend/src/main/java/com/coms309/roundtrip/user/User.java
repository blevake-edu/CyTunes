package com.coms309.roundtrip.user;

import com.coms309.roundtrip.likes.Likes;
import com.coms309.roundtrip.playlists.Playlists;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode
@Entity
@Schema(description = "User details")
public class User {

    //comment
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Schema(description = "Unique ID of user",accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "First name of user", example = "Test name" )
    @Column(name = "firstname", length = 20, nullable = false)
    private String firstname;

    @Schema(description = "Last name of user", example = "Test last name")
    @Column(name = "lastname", length = 20 , nullable = false)
    private String lastname;

    @Schema(description = "username of user", example = "testusername")
    @Column(name = "username", length = 30, nullable = false)
    private String username;

    @Schema(description = "email of user", example = "user@email.com")
    @Column(name = "email", length = 50, nullable = false)
    private String email;

    @Schema(description = "password of user", example = "password123")
    @Column(name = "password", length = 30, nullable = false)
    private String password;

    @Schema(description= "role of user (admin, user, creator)", example = "USER")
    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false)
    private UserRole userRole;

    @Lob
    @JsonIgnore
    @Column(name = "profilepic")
    private byte[] profilePic;

    @Schema(description = "File path name for image (POST wont ask for this)", example = "pic.png")
    @Column(name = "file_path", length = 200)
    @JsonIgnore
    private String filePath;


    @ManyToMany
    @JoinTable(
            name = "shared_playlists",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "playlist_id")
    )
    @JsonIgnore
    private Set<Playlists> playlists;

    public User() {
    }

    public User(String firstname, String lastname, String username, String email, String password, UserRole userRole, byte[] profilePic, String filePath) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.username = username;
        this.email = email;
        this.password = password;
        this.userRole = userRole;
        this.profilePic = profilePic;
        this.filePath = filePath;
    }

    public byte[] getProfilePic() {
        return profilePic;
    }

    public void setProfilePic(byte[] profilePic) {
        this.profilePic = profilePic;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public Set<Playlists> getPlaylists() {
        return playlists;
    }

    public void setPlaylists(Set<Playlists> playlists) {
        this.playlists = playlists;
    }

    public void addPlaylist(Playlists playlist) {
        this.playlists.add(playlist);
        playlist.getUsers().add(this);
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
