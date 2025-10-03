package com.coms309.roundtrip.listeningSessions;

import com.coms309.roundtrip.playlists.PlaylistService;
import com.coms309.roundtrip.playlists.Playlists;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ListeningSessionWebSocketHandler extends TextWebSocketHandler {

    private Map<Long, List<WebSocketSession>> sessionListeners = new HashMap<>();
    private final PlaylistService playlistService;

    @Autowired
    public ListeningSessionWebSocketHandler(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long playlistId = (Long) session.getAttributes().get("playlistId");

        // Retrieve playlist details if needed
        Playlists playlist = playlistService.getPlaylist(playlistId);

        // Add session to the list of listeners
        sessionListeners.computeIfAbsent(playlistId, k -> new ArrayList<>()).add(session);

        // Send initial playlist details to the new listener
        broadcastMessage(playlistId, "User has joined the session");
    }

    private void broadcastMessage(Long playlistId, String message) throws IOException {
        List<WebSocketSession> listeners = sessionListeners.get(playlistId);
        if (listeners != null) {
            for (WebSocketSession listener : listeners) {
                listener.sendMessage(new TextMessage(message));
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Map<String, String> parsedMessage = parseMessage(message);
        String action = parsedMessage.get("action");
        Long playlistId = (Long) session.getAttributes().get("playlistId");

        switch(action) {
            case "play":
                broadcastControlAction(playlistId, "play");
                break;
            case "pause":
                broadcastControlAction(playlistId, "pause");
                break;
            case "next":
                broadcastControlAction(playlistId, "next");
                break;
        }
    }

    private Map<String, String> parseMessage(TextMessage message) {
        Map<String, String> messageMap = new HashMap<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            messageMap = objectMapper.readValue(message.getPayload(), new TypeReference<Map<String, String>>() {});
        } catch (IOException e) {
            e.printStackTrace();
        }
        return messageMap;
    }

    private void broadcastControlAction(Long playlistId, String action) throws IOException {
        List<WebSocketSession> listeners = sessionListeners.get(playlistId);
        if (listeners != null) {
            Map<String, String> actionData = Map.of("action", action);
            String message = new ObjectMapper().writeValueAsString(actionData);

            for (WebSocketSession listener : listeners) {
                listener.sendMessage(new TextMessage(message));
            }
        }
    }

    //


}