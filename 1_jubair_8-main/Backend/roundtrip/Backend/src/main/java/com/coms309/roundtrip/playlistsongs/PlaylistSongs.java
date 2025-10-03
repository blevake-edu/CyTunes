package com.coms309.roundtrip.playlistsongs;

import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.songs.Songs;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "playlist_songs")
public class PlaylistSongs {

    @EmbeddedId
    @Schema(description = "Composite key for PlaylistSongs")
    private PlaylistSongsKey id = new PlaylistSongsKey();

    @ManyToOne
    @MapsId("playlistId")
    @JoinColumn(name = "playlist_id", nullable = false)
    @JsonBackReference("playlistReference")
    @Schema(description = "Playlist that the song is in")
    private Playlists playlist;

    @ManyToOne
    @MapsId("songId")
    @JoinColumn(name = "song_id", nullable = false)
    @JsonBackReference("playlistSongsReference")
    @Schema(description = "Song part of the playlist")
    private Songs song;


    @Schema(description = "When the song was added to the playlist")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd")
    private LocalDate addedAt;


    public PlaylistSongs() {
    }

    public PlaylistSongs(Playlists playlist, Songs song, LocalDate addedAt) {
        this.playlist = playlist;
        this.song = song;
        this.addedAt = addedAt;
    }

    public PlaylistSongsKey getId() {
        return id;
    }

    public void setId(PlaylistSongsKey id) {
        this.id = id;
    }

    public Playlists getPlaylist() {
        return playlist;
    }

    public void setPlaylist(Playlists playlist) {
        this.playlist = playlist;
        if (this.id == null) {
            this.id = new PlaylistSongsKey();
        }
        this.id.setPlaylistId(playlist.getPlaylistId());
    }

    public Songs getSong() {
        return song;
    }

    public void setSong(Songs song) {
        this.song = song;
        if (this.id == null) {
            this.id = new PlaylistSongsKey();
        }
        this.id.setSongId(song.getSongId());
    }

    public LocalDate getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDate addedAt) {
        this.addedAt = addedAt;
    }
}
