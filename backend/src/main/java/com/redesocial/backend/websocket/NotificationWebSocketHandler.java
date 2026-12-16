package com.redesocial.backend.websocket;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.redesocial.backend.dto.post.NotificationResponseDTO;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final ObjectMapper objectMapper;
    private final Map<Long, Set<WebSocketSession>> sessionsByUserId = new ConcurrentHashMap<>();

    public NotificationWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // registra sessão de notificações
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long studentId = WebSocketAuthHelper.resolveStudentId(session);
        if (studentId != null) {
            sessionsByUserId
                .computeIfAbsent(studentId, k -> ConcurrentHashMap.newKeySet())
                .add(session);
        }
    }

    // remove sessão de notificações
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long studentId = WebSocketAuthHelper.resolveStudentId(session);
        if (studentId != null) {
            removeSession(studentId, session);
        }
    }

    // envia notificação em tempo real
    public void sendToStudent(Long recipientId, NotificationResponseDTO notification) {
        Set<WebSocketSession> sessions = sessionsByUserId.get(recipientId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        TextMessage message;
        try {
            message = new TextMessage(objectMapper.writeValueAsString(notification));
        } catch (JacksonException e) {
            log.error("Falha ao serializar notificação para usuário {}", recipientId, e);
            return;
        }

        for (WebSocketSession ws : sessions) {
            if (!ws.isOpen()) {
                removeSession(recipientId, ws);
                continue;
            }
            try {
                synchronized (ws) {
                    if (ws.isOpen()) {
                        ws.sendMessage(message);
                    }
                }
            } catch (IOException e) {
                log.warn("Falha ao enviar notificação para sessão {} do usuário {}; removendo sessão", ws.getId(), recipientId, e);
                removeSession(recipientId, ws);
            }
        }
    }

    private void removeSession(Long studentId, WebSocketSession session) {
        Set<WebSocketSession> sessions = sessionsByUserId.get(studentId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                sessionsByUserId.remove(studentId);
            }
        }
    }
}