package com.coms309.roundtrip.playlists;

import com.coms309.roundtrip.playlistsongs.PlaylistSongs;
import com.coms309.roundtrip.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;


@Entity
public class Playlists {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "playlist_id")
    @Schema(description = "Unique id of playlist", example = "0", accessMode = Schema.AccessMode.READ_ONLY)
    private Long playlistId;

    @Schema(description = "Name for the playlist", example = "Awesome playlist")
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    @Schema(description = "User who owns the playlist")
    private User owner;

    @Schema(description = "Whether or not the playlist is shared.", example = "true")
    @Column(name = "shared", nullable = false)
    private Boolean shared;

    @OneToMany(mappedBy = "playlist")
    @JsonManagedReference("playlistReference")
    @Schema(description = "List of songs in playlist", accessMode = Schema.AccessMode.READ_ONLY)
    private Set<PlaylistSongs> playlistSongs;

    /**
     * Users part of playlist
     */
    @ManyToMany(mappedBy = "playlists")
    @JsonIgnore
    private Set<User> users;

    public Set<PlaylistSongs> getPlaylistSongs() {
        return playlistSongs;
    }

    public void setPlaylistSongs(Set<PlaylistSongs> playlistSongs) {
        this.playlistSongs = playlistSongs;
    }

    //Default Constructor
    public Playlists() {}

    /**
     *
     * @param playlistId
     * @param name
     * @param owner
     * @param shared
     */
    public Playlists(Long playlistId, String name, User owner, Boolean shared) {
        this.playlistId = playlistId;
        this.name = name;
        this.owner = owner;
        this.shared = shared;
    }

    public Long getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(Long playlistId) {
        this.playlistId = playlistId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Boolean getShared() {
        return shared;
    }

    public void setShared(Boolean shared) {
        this.shared = shared;
    }

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public void addUser(User user) {
        this.users.add(user);
        user.getPlaylists().add(this);
    }
}
