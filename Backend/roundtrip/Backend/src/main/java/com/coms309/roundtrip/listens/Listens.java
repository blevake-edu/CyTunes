package com.coms309.roundtrip.listens;

import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Listens {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "listen_id")
    @Schema(description = "Unique id of listen", example = "0", accessMode = Schema.AccessMode.READ_ONLY)
    private Long listenId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @Schema(description = "User who owns the listen")
    private User user;

    @ManyToOne
    @JoinColumn(name = "song_id", nullable = false)
    @Schema(description = "Song that has been listened to")
    private Songs song;

    @Column(name = "listen_date", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    @Schema(description = "Listen date of the song", example = "2024/01/15", type = "string", format = "date")
    private LocalDateTime listenDate;

    public Listens() {
    }

    public Listens(User user, Songs song) {
        this.user = user;
        this.song = song;
        this.listenDate = LocalDateTime.now();
    }

    public Long getListenId() {
        return listenId;
    }

    public void setListenId(Long listenId) {
        this.listenId = listenId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Songs getSong() {
        return song;
    }

    public void setSong(Songs song) {
        this.song = song;
    }

    public LocalDateTime getListenDate() {
        return listenDate;
    }

    public void setListenDate(LocalDateTime listenDate) {
        this.listenDate = listenDate;
    }
}