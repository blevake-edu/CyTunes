package com.coms309.roundtrip.notifications;


import com.coms309.roundtrip.usernotifications.UserNotifications;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/user/{userId}")
    public List<UserNotifications> getUserNotifications(@PathVariable Long userId) {
        return notificationService.getUserNotifications(userId);
    }

    @PostMapping("/user/{userId}/notification/{notificationId}/read")
    public void markNotificationAsRead(@PathVariable Long userId, @PathVariable Long notificationId) {
        notificationService.markNotificationAsRead(userId, notificationId);
    }

    // Endpoint to notify followers about a new song (for testing purposes)
    @PostMapping("/notify/{userId}")
    public void notifyFollowers(@PathVariable Long userId, @RequestParam String songTitle) {
        notificationService.notifyFollowersAboutNewSong(userId, songTitle);
    }
}
