package com.coms309.roundtrip.following;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.coms309.roundtrip.user.User;

@Entity
@Table(name = "Following")
public class Following {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique ID of follow",accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "follower_id", nullable = false)
    @Schema(description = "The person who is following someone")
    private User follower;

    @ManyToOne
    @JoinColumn(name = "following_id", nullable = false)
    @Schema(description = "The person being followed")
    private User following;

    public Following() {
    }

    public Following(User follower, User following) {
        this.follower = follower;
        this.following = following;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getFollower() {
        return follower;
    }

    public void setFollower(User follower) {
        this.follower = follower;
    }

    public User getFollowing() {
        return following;
    }

    public void setFollowing(User following) {
        this.following = following;
    }

}
