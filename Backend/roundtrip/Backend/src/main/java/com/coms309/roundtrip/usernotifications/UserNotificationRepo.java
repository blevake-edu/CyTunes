package com.coms309.roundtrip.usernotifications;

import com.coms309.roundtrip.notifications.Notifications;
import com.coms309.roundtrip.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserNotificationRepo extends JpaRepository<UserNotifications, Long> {
    List<UserNotifications> findByUser(User user);

    Optional<UserNotifications> findByUserAndNotification(User user, Notifications notifications);

    List<UserNotifications> findByUserAndIsReadFalse(User user);
}


