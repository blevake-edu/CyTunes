package com.coms309.roundtrip.comments;

import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Comments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comment_id", nullable = false)
    private Long commentId;

    @ManyToOne
    @JoinColumn(name = "song_id", nullable = false)
    private Songs songId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User userId;

    @ManyToOne
    @JoinColumn(name = "parent_comment_id", nullable = true)
    private Comments parentComment;

    @Lob
    @Column(name = "comment_text")
    private String commentText;

    @Column(columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime timestamp;


    private String imageUrl;
    private String emoji;



    public Comments() {
    }

    public Comments(Songs songId, User userId, String commentText, String imageUrl, String emoji) {
        this.songId = songId;
        this.userId = userId;
        this.commentText = commentText;
        this.imageUrl = imageUrl;
        this.emoji = emoji;
        this.timestamp = LocalDateTime.now();
    }

    public Songs getSongId() {
        return songId;
    }

    public void setSongId(Songs songId) {
        this.songId = songId;
    }

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public User getUserId() {
        return userId;
    }

    public void setUserId(User userId) {
        this.userId = userId;
    }

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Comments getParentComment() {
        return parentComment;
    }

    public void setParentComment(Comments parentComment) {
        this.parentComment = parentComment;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

}
