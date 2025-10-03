package com.coms309.roundtrip.comments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration
@EnableWebSocket
public class CommentSocketConfig implements WebSocketConfigurer {

    @Autowired
    private CommentWebSocketHandler commentWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
       registry.addHandler(commentWebSocketHandler, "/ws/comments/{songId}")
               .setAllowedOrigins("*")
                .addInterceptors(new WebSocketHandshakeInterceptor());
    }
}
