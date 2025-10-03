package com.example.cytunes;

/**
 * Object class for Comments. Contains getters and setters.
 * @author Allison Arnold
 */
public class Comment {

    /**
     * Username of the user
     */
    private String username;

    /**
     * The user-typed contents of a comment
     */
    private String commentText;

    /**
     * Any emoji icon
     */
    private String emoji;

    /**
     * The time at which the comment was sent
     */
    private String timestamp;

    /**
     * Comment constructor
     * @param username
     * @param commentText
     * @param emoji
     * @param timestamp
     */
    public Comment(String username, String commentText, String emoji, String timestamp) {
        this.username = username;
        this.commentText = commentText;
        this.emoji = emoji;
        this.timestamp = timestamp;
    }

    /**
     * Username getter
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * commentText getter
     * @return commentText
     */
    public String getCommentText() {
        return commentText;
    }

    /**
     * Emoji getter
     * @return emoji
     */
    public String getEmoji() {
        return emoji;
    }

    /**
     * Timestamp getter
     * @return timestamp
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Username setter
     * @param username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * CommentText setter
     * @param commentText
     */
    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    /**
     * Emoji setter
     * @param emoji
     */
    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    /**
     * Timestamp setter
     * @param timestamp
     */
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
