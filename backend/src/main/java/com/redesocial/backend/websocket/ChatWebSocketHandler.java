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

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.redesocial.backend.dto.chat.ChatMessageRequestDTO;
import com.redesocial.backend.dto.chat.ChatMessageResponseDTO;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.StudentRepository;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    private final StudentRepository studentRepository;
    private final Map<Long, Set<WebSocketSession>> sessionsByUserId = new ConcurrentHashMap<>();
    private final Map<Long, Set<Long>> membersByGroupId = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(ObjectMapper objectMapper, StudentRepository studentRepository) {
        this.objectMapper = objectMapper;
        this.studentRepository = studentRepository;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long senderId = resolveStudentId(session);
        if (senderId != null) {
            sessionsByUserId
                .computeIfAbsent(senderId, k -> ConcurrentHashMap.newKeySet())
                .add(session);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long senderId = resolveStudentId(session);
        if (senderId != null) {
            Set<WebSocketSession> sessions = sessionsByUserId.get(senderId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    sessionsByUserId.remove(senderId);
                }
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long senderId = resolveStudentId(session);
        if (senderId == null || message.getPayload().isBlank()) {
            return;
        }

        try {
            ChatMessageRequestDTO request = objectMapper.readValue(
                message.getPayload(),
                ChatMessageRequestDTO.class
            );

            if (request.type() == null || request.targetId() == null
                    || request.content() == null || request.content().isBlank()) {
                return;
            }

            String senderName = resolveSenderName(senderId);

            switch (request.type()) {
                case DIRECT -> handleDirectMessage(senderId, senderName, request);
                case GROUP -> handleGroupMessage(senderId, senderName, request);
            }
        } catch (JacksonException e) {
            throw new IllegalStateException("Falha ao processar mensagem de chat", e);
        }
    }

    private void handleDirectMessage(Long senderId, String senderName, ChatMessageRequestDTO request) {
        Long recipientId = request.targetId();

        ChatMessageResponseDTO response = ChatMessageResponseDTO.fromDirect(
            senderId,
            senderName,
            recipientId,
            request.content()
        );
        sendToUser(recipientId, response);
        sendToUser(senderId, response);
    }

    private void handleGroupMessage(Long senderId, String senderName, ChatMessageRequestDTO request) {
        Long groupId = request.targetId();
        Set<Long> members = membersByGroupId.get(groupId);

        if (members == null || !members.contains(senderId)) {
            return;
        }

        ChatMessageResponseDTO response = ChatMessageResponseDTO.fromGroup(
            senderId,
            senderName,
            groupId,
            request.content()
        );

        for (Long memberId : members) {
            sendToUser(memberId, response);
        }
    }

    public void registerGroupMember(Long groupId, Long studentId) {
        membersByGroupId
            .computeIfAbsent(groupId, k -> ConcurrentHashMap.newKeySet())
            .add(studentId);
    }

    private void sendToUser(Long userId, ChatMessageResponseDTO payload) {
        Set<WebSocketSession> sessions = sessionsByUserId.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        try {
            TextMessage textMessage = new TextMessage(objectMapper.writeValueAsString(payload));
            for (WebSocketSession ws : sessions) {
                if (ws.isOpen()) {
                    ws.sendMessage(textMessage);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao enviar mensagem para usuário " + userId, e);
        }
    }

    private String resolveSenderName(Long senderId) {
        return studentRepository.findById(senderId)
            .map(Student::getName)
            .orElse("Estudante #" + senderId);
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