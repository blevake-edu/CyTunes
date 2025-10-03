package com.coms309.roundtrip.listeningSessions;

import com.coms309.roundtrip.playlists.Playlists;
import jakarta.persistence.*;

@Entity
public class ListeningSessions {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "session_id", nullable = false)
        private Long sessionId;

        @ManyToOne
        @JoinColumn(name = "playlist_id", nullable = false)
        private Playlists playlist;

        public ListeningSessions(Long sessionId, Playlists playlist) {
                this.sessionId = sessionId;
                this.playlist = playlist;
        }

        public ListeningSessions() {

        }

        public Long getSessionId() {
                return sessionId;
        }

        public void setSessionId(Long sessionId) {
                this.sessionId = sessionId;
        }

        public Playlists getPlaylist() {
                return playlist;
        }

        public void setPlaylist(Playlists playlist) {
                this.playlist = playlist;
        }
}

