package com.coms309.roundtrip.notifications;

import com.coms309.roundtrip.following.FollowingRepo;
import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserRepo;
import com.coms309.roundtrip.usernotifications.UserNotificationRepo;
import com.coms309.roundtrip.usernotifications.UserNotifications;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepo notificationRepository;

    @Autowired
    private UserNotificationRepo userNotificationRepository;

    @Autowired
    private FollowingRepo followingRepository;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private  NotificationWebSocketHandler notificationWebSocketHandler;

    public void notifyFollowersAboutNewSong(Long userId, String songTitle) {
        // Create and save notification
        Notifications notification = new Notifications();
        Optional<User> artist = userRepo.findById(userId);
        String artistName = artist.get().getUsername();
        notification.setMessage("New song uploaded by " + artistName + ": "  + songTitle);
        notificationRepository.save(notification);

        // Fetch followers
        List<User> followers = followingRepository.findFollowersByUserId(userId);

        // Save notification for each follower
        for (User follower : followers) {
            UserNotifications userNotification = new UserNotifications();
            userNotification.setUser(follower);
            userNotification.setNotification(notification);
            userNotificationRepository.save(userNotification);

            notificationWebSocketHandler.sendNotification(follower.getId().toString(), notification.getMessage());
        }
    }

    public List<UserNotifications> getUserNotifications(Long userId) {
        Optional<User> user = userRepo.findById(userId);
        User userReal = user.get();
        return userNotificationRepository.findByUser(userReal);
    }

    public void markNotificationAsRead(Long userId, Long notificationId) {
        Optional<User> user = userRepo.findById(userId);
        User userReal = user.get();
        Optional<Notifications> notifications = notificationRepository.findById(notificationId);
        Notifications noti = notifications.get();
        Optional<UserNotifications> userNotificationOpt = userNotificationRepository.findByUserAndNotification(userReal, noti);

        UserNotifications userNotification = userNotificationOpt
                .orElseThrow(() -> new RuntimeException("UserNotification not found"));
        userNotification.setRead(true);
        userNotificationRepository.save(userNotification);
    }

}


