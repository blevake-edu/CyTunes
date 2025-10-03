package com.coms309.roundtrip.songs;

import com.coms309.roundtrip.likes.Likes;
import com.coms309.roundtrip.playlists.Playlists;
import com.coms309.roundtrip.playlistsongs.PlaylistSongs;
import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.albums.Albums;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;


@Entity
public class Songs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "song_id")
    @Schema(description = "Unique ID of song", example = "0")
    private Long songId;

    @Schema(description = "Title of song", example = "Cool Song")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @ManyToOne
    @JoinColumn(name = "artist_id", nullable = false)
    @JsonIgnoreProperties({"songs", "likes"})
    @Schema(description = "Artist, (User type). POST will only ask for id of existing user.")
    private User artistId;

    // Make a list in the future
    @Column(name = "genre", length = 255 )
    @Schema(description = "Primary genre of song", example = "Rock")
    private String genre;

    @ManyToOne
    @JoinColumn (name = "album_id")
    @JsonIgnoreProperties({"songs", "creator", "likes"})
    @Schema(description = "Album that song may belong to.")
    private Albums albumId;

    // Treat like release data
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "YYYY/MM/DD")
    @Column(name = "upload_date")
    @Schema(description = "Upload date of song in format YYY/MM/DD")
    private LocalDate uploadDate;


    @Schema(description = "File path name for song (POST wont ask for this)", example = "song.mp3")
    @Column(name = "file_path", length = 200)
    private String filePath;


    /**
     * This has the binary data for the mp3 player
     */
    @Lob
    @Column(name = "songdata")
    @JsonIgnore
    private byte[] songdata;

    /**
     * Only used for admin to get playlist information
     */
    @OneToMany(mappedBy = "song")
    @JsonManagedReference("playlistSongsReference")
    @JsonIgnore
    private Set<PlaylistSongs> playlistSongs;




    public Songs() {
    }

    /**
     *
     * @param title
     * @param artistId
     * @param genre
     * @param albumId
     * @param uploadDate
     * @param filePath
     * @param songdata
     */
    public Songs(String title, User artistId, String genre, Albums albumId, LocalDate uploadDate, String filePath, byte[] songdata) {
        this.title = title;
        this.artistId = artistId;
        this.genre = genre;
        this.albumId = albumId;
        this.uploadDate = uploadDate;
        this.filePath = filePath;
        this.songdata = songdata;
    }

    public byte[] getSongdata() {
        return songdata;
    }

    public void setSongdata(byte[] songdata) {
        this.songdata = songdata;
    }

    public Long getSongId() {
        return songId;
    }

    public void setSongId(Long songId) {
        this.songId = songId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public User getArtistId() {
        return artistId;
    }

    public void setArtistId(User artistId) {
        this.artistId = artistId;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Albums getAlbumId() {
        return albumId;
    }

    public void setAlbumId(Albums albumId) {
        this.albumId = albumId;
    }

    public LocalDate getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(LocalDate uploadDate) {
        this.uploadDate = uploadDate;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Set<PlaylistSongs> getPlaylistSongs() {
        return playlistSongs;
    }

    public void setPlaylistSongs(Set<PlaylistSongs> playlistSongs) {
        this.playlistSongs = playlistSongs;
    }
}
