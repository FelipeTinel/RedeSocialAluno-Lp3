package com.redesocial.backend.websocket;

import java.io.IOException;
import java.security.Principal;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import tools.jackson.databind.ObjectMapper;
import com.redesocial.backend.dto.post.NotificationResponseDTO;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final Map<Long, Set<WebSocketSession>> sessionsByUserId = new ConcurrentHashMap<>();

    public NotificationWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long studentId = resolveStudentId(session);
        if (studentId != null) {
            sessionsByUserId
                .computeIfAbsent(studentId, k -> ConcurrentHashMap.newKeySet())
                .add(session);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long studentId = resolveStudentId(session);
        if (studentId != null) {
            Set<WebSocketSession> sessions = sessionsByUserId.get(studentId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    sessionsByUserId.remove(studentId);
                }
            }
        }
    }

    public void sendToStudent(Long recipientId, NotificationResponseDTO notification) {
        Set<WebSocketSession> sessions = sessionsByUserId.get(recipientId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(notification);
            TextMessage message = new TextMessage(json);
            for (WebSocketSession ws : sessions) {
                if (ws.isOpen()) {
                    ws.sendMessage(message);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao enviar notificação via WebSocket", e);
        }
    }

    private Long resolveStudentId(WebSocketSession session) {
        Principal principal = session.getPrincipal();
        if (principal == null || principal.getName() == null) {
            return null;
        }
        try {
            return Long.valueOf(principal.getName());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}