package com.coms309.roundtrip.notifications;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepo extends JpaRepository<Notifications, Long> {
}
