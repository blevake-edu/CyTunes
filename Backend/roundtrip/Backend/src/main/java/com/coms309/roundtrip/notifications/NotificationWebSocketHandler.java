package com.coms309.roundtrip.notifications;

import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserRepo;
import com.coms309.roundtrip.usernotifications.UserNotificationRepo;
import com.coms309.roundtrip.usernotifications.UserNotifications;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.CloseStatus;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {


    private final UserRepo userRepo;


    private final UserNotificationRepo uNotifRepo;


    private Map<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    @Autowired
    public NotificationWebSocketHandler(UserRepo userRepo, UserNotificationRepo uNotifRepo) {
        this.userRepo = userRepo;
        this.uNotifRepo = uNotifRepo;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // Extract user ID from query parameters
        String userId = session.getUri().getQuery().split("=")[1];
        userSessions.put(userId, session);

        try {
            // Fetch the user from the repository
            Optional<User> userOpt = userRepo.findById(Long.valueOf(userId));

            if (userOpt.isPresent()) {
                User userReal = userOpt.get();

                // Fetch unread notifications for the user
                List<UserNotifications> unreadNotis = uNotifRepo.findByUserAndIsReadFalse(userReal);

                // Send unread notifications to the user
                for (UserNotifications notification : unreadNotis) {
                    sendNotification(userId, notification.getNotification().getMessage());
                }

                // Logging for debugging
                System.out.println("User found: " + userReal.getUsername() + ", sent unread notifications.");
            } else {
                System.out.println("User not found with ID: " + userId);
            }
        } catch (Exception e) {
            System.out.println("Error fetching user or sending notifications: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        userSessions.values().remove(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // Handle incoming messages if needed
    }

    public void sendNotification(String userId, String message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
