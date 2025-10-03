package com.example.cytunes;

public class PlaylistItemObject {
    private String playlistName;
    private String playlistId;

    public PlaylistItemObject(String name, String id) {
        this.playlistName = name;
        this.playlistId = id;
    }

    public String getPlaylistName() {
        return playlistName;
    }

    public String getPlaylistId() {
        return playlistId;
    }
}

