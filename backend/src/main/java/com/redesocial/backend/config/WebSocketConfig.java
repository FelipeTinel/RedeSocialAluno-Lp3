package com.redesocial.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.redesocial.backend.websocket.ChatWebSocketHandler;
import com.redesocial.backend.websocket.NotificationWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final NotificationWebSocketHandler notificationHandler;
    private final ChatWebSocketHandler chatHandler;

    public WebSocketConfig(
            NotificationWebSocketHandler notificationHandler,
            ChatWebSocketHandler chatHandler) {
        this.notificationHandler = notificationHandler;
        this.chatHandler = chatHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
            .addHandler(notificationHandler, "/ws/notifications")
            .setAllowedOrigins("http://localhost:4200");

        registry
            .addHandler(chatHandler, "/ws/chat")
            .setAllowedOrigins("http://localhost:4200");
    }
}
