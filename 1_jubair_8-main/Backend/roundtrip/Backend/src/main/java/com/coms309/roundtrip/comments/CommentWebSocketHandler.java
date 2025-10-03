package com.coms309.roundtrip.comments;

import com.coms309.roundtrip.songs.SongService;
import com.coms309.roundtrip.songs.Songs;
import com.coms309.roundtrip.user.User;
import com.coms309.roundtrip.user.UserService;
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
public class CommentWebSocketHandler extends TextWebSocketHandler {


    private Map<Long, List<WebSocketSession>> songSessions = new HashMap<>();


    private final CommentRepo commentRepository;
    private final SongService songService;
    private final UserService userService;

    @Autowired
    public CommentWebSocketHandler(CommentRepo commentRepository, SongService songService, UserService userRepository) {
        this.commentRepository = commentRepository;
        this.songService = songService;
        this.userService = userRepository;
    }
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Object songIdAttr = session.getAttributes().get("songId");
        Long songId = songIdAttr instanceof Long ? (Long) songIdAttr : Long.valueOf(songIdAttr.toString());

        Songs song = songService.getSong(songId);

        // Fetch existing comments for the song
        List<Comments> existingComments = commentRepository.findBySongId(song);

        // Send existing comments to the new session
        ObjectMapper objectMapper = new ObjectMapper();
        for (Comments comment : existingComments) {
            Map<String, String> commentData = new HashMap<>();
            commentData.put("commentText", comment.getCommentText());
            commentData.put("username", comment.getUserId().getUsername());
            commentData.put("emoji", comment.getEmoji() != null ? comment.getEmoji() : "");
            commentData.put("timestamp", comment.getTimestamp() != null ? comment.getTimestamp().toString() : "");
            commentData.put("commentId", comment.getCommentId().toString()); // Include comment ID for replies
            commentData.put("parentCommentId", comment.getParentComment() != null ? comment.getParentComment().getCommentId().toString() : "");

            try {
                String message = objectMapper.writeValueAsString(commentData);
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        songSessions.computeIfAbsent(songId, k -> new ArrayList<>()).add(session);
    }




    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // Parse and handle message
        Map<String, String> parsedMessage = parseMessage(message);
        System.out.println("Received parsed message: " + parsedMessage);

        Long userId = Long.valueOf(parsedMessage.getOrDefault("userId", "0"));
        String commentText = parsedMessage.getOrDefault("commentText", "");
        String imageUrl = parsedMessage.getOrDefault("imageUrl", "");
        String emoji = parsedMessage.getOrDefault("emoji", "");
        Long parentCommentId = parsedMessage.get("parentCommentId") != null ? Long.valueOf(parsedMessage.get("parentCommentId")) : null;
        Long songId = (Long) session.getAttributes().get("songId");

        if (userId == 0){
            throw new IllegalArgumentException("User id missing");
        }
        Songs song = songService.getSong(songId);
        User user = userService.getUser(userId);
        Comments parentComment = parentCommentId != null ? commentRepository.findById(parentCommentId).orElse(null) : null;

        // Save to DB and broadcast
        Comments comment = new Comments(song, user, commentText, imageUrl, emoji);
        comment.setParentComment(parentComment);
        commentRepository.save(comment);
        broadcastComment(songId, comment);
    }

    private void broadcastComment(Long songId, Comments comment) throws IOException {
        List<WebSocketSession> sessions = songSessions.get(songId);
        if (sessions != null) {
            for (WebSocketSession session : sessions) {
                try {
                    Map<String, String> commentData = new HashMap<>();
                    commentData.put("commentText", comment.getCommentText());
                    commentData.put("username", comment.getUserId().getUsername());
                    commentData.put("emoji", comment.getEmoji() != null ? comment.getEmoji() : "");
                    commentData.put("timestamp", comment.getTimestamp().toString());

                    ObjectMapper objectMapper = new ObjectMapper();
                    String message = objectMapper.writeValueAsString(commentData);
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private Map<String, String> parseMessage(TextMessage message) {
        Map<String, String> messageMap = new HashMap<>();
        try {
            // Assuming the message payload is a JSON string
            ObjectMapper objectMapper = new ObjectMapper();
            messageMap = objectMapper.readValue(message.getPayload(), new TypeReference<Map<String, String>>() {});
        } catch (IOException e) {
            e.printStackTrace();
        }
        return messageMap;
    }

}
