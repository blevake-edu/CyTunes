package com.coms309.roundtrip.albums;
import com.coms309.roundtrip.user.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Entity
public class Albums {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "album_id")
    @Schema(description = "Unique identifier for the album", example = "1")
    private Long albumId;

    @Column(name = "title", nullable = false, length = 50)
    @Schema(description = "Title of the album", example = "Greatest Hits")
    private String title;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    @Schema(description = "The artist (user) who created the album")
    private User creator;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd")
    @Column(name = "release_date")
    @Schema(description = "Release date of the album", example = "2024/01/15", type = "string", format = "date")
    private LocalDate releaseDate;

    //Default Constructor
    public Albums() {}

    public Albums(String title, User creator, LocalDate releaseDate) {
        this.title = title;
        this.creator = creator;
        this.releaseDate = releaseDate;
    }

    public Long getAlbumId() {
        return albumId;
    }

    public void setAlbumId(Long albumId) {
        this.albumId = albumId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }
}
