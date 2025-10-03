package com.coms309.roundtrip.listens;

import io.swagger.v3.oas.annotations.media.Schema;

public class UserSongListenCount {

    @Schema(description = "User who owns the listen")
    private Long userId;

    @Schema(description = "Song that has been listened to")
    private Long songId;

    @Schema(description = "Number of listens", example = "3")
    private Long listenCount;

    public UserSongListenCount(Long userId, Long songId, Long listenCount) {
        this.userId = userId;
        this.songId = songId;
        this.listenCount = listenCount;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSongId() {
        return songId;
    }

    public void setSongId(Long songId) {
        this.songId = songId;
    }

    public Long getListenCount() {
        return listenCount;
    }

    public void setListenCount(Long listenCount) {
        this.listenCount = listenCount;
    }
}
