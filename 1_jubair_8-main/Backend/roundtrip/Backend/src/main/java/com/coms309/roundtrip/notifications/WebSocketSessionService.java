package com.coms309.roundtrip.notifications;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class WebSocketSessionService {
    private final ConcurrentMap<String, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    public void addSession(String userId, WebSocketSession session) {
        userSessions.put(userId, session);
    }

    public WebSocketSession getSession(String userId) {
        return userSessions.get(userId);
    }

    public void removeSession(String userId) {
        userSessions.remove(userId);
    }
}

