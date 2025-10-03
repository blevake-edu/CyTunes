package com.coms309.roundtrip.listeningSessions;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private ListeningSessionWebSocketHandler listeningSessionWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(listeningSessionWebSocketHandler, "/ws/listen/{playlistId}")
                .setAllowedOrigins("*")
                .addInterceptors(new ListeningSessionHandshakeInterceptor());
    }
}
