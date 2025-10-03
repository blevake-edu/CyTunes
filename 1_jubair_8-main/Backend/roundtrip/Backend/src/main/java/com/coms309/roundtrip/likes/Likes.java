package com.coms309.roundtrip.likes;

import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Likes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "like_id")
    @Schema(description = "Unique identifier for likes", example = "1")
    private Long likeId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
  //  @JsonBackReference("userLikesReference")
    @JsonIgnore
    @Schema(description = "Unique identifier for the users", example = "1")
    private User userId;

    @ManyToOne
    @JoinColumn(name = "song_id", nullable = false)
 //   @JsonBackReference("likesReference")
    @JsonIgnore
    @Schema(description = "Unique identifier for songs", example = "1")
    private Songs songId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "YYYY/MM/DD")
    @Column(name = "liked_at")
    @Schema(description = "Timestamp for when a user liked a song", example = "2024/01/15", type = "string", format = "date")
    private LocalDate likedAt;

    public Likes() {}

    public Likes(User userId, Songs songId, LocalDate likedAt) {
        this.userId = userId;
        this.songId = songId;
        this.likedAt = likedAt;
    }

    public Long getLikeId() {
        return likeId;
    }

    public void setLikeId(Long likeId) {
        this.likeId = likeId;
    }

    public User getUserId() {
        return userId;
    }

    public void setUserId(User userId) {
        this.userId = userId;
    }

    public Songs getSong_id() {
        return songId;
    }

    public void setSong_id(Songs songId) {
        this.songId = songId;
    }

    public LocalDate getLikedAt() {
        return likedAt;
    }

    public void setLikedAt(LocalDate likedDate) {
        this.likedAt = likedDate;
    }
}
