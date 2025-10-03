package com.coms309.roundtrip.notifications;


import com.coms309.roundtrip.usernotifications.UserNotifications;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "notifications")
public class Notifications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserNotifications> userNotifications = new HashSet<>();

    // Getters and Setters


    public Notifications() {
    }

    public Notifications(Set<UserNotifications> userNotifications, LocalDateTime createdAt, String message) {
        this.userNotifications = userNotifications;
        this.createdAt = createdAt;
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Set<UserNotifications> getUserNotifications() {
        return userNotifications;
    }

    public void setUserNotifications(Set<UserNotifications> userNotifications) {
        this.userNotifications = userNotifications;
    }
}
