package com.redesocial.backend.websocket;

import java.io.IOException;
import java.util.Collection;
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

import com.redesocial.backend.dto.chat.ChatMessageRequestDTO;
import com.redesocial.backend.dto.chat.ChatMessageResponseDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupChatEventDTO;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.StudentRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);

    private final ObjectMapper objectMapper;
    private final StudentRepository studentRepository;
    private final Map<Long, Set<WebSocketSession>> sessionsByUserId = new ConcurrentHashMap<>();
    private final Map<Long, Set<Long>> membersByGroupId = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(ObjectMapper objectMapper, StudentRepository studentRepository) {
        this.objectMapper = objectMapper;
        this.studentRepository = studentRepository;
    }

    // registra sessão websocket conectada
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long senderId = WebSocketAuthHelper.resolveStudentId(session);
        if (senderId != null) {
            sessionsByUserId
                .computeIfAbsent(senderId, k -> ConcurrentHashMap.newKeySet())
                .add(session);
        }
    }

    // remove sessão websocket desconectada
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long senderId = WebSocketAuthHelper.resolveStudentId(session);
        if (senderId != null) {
            removeSession(senderId, session);
        }
    }

    // processa mensagem websocket recebida
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long senderId = WebSocketAuthHelper.resolveStudentId(session);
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
            log.warn("Payload inválido recebido na sessão WebSocket {} do usuário {}: {}", session.getId(), senderId, e.getMessage());
        }
    }

    // envia mensagem direta em tempo real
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

    // envia mensagem para grupo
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

    // registra membro no grupo
    public void registerGroupMember(Long groupId, Long studentId) {
        membersByGroupId
            .computeIfAbsent(groupId, k -> ConcurrentHashMap.newKeySet())
            .add(studentId);
    }

    // envia payload para sessões do usuário
    private void sendToUser(Long userId, Object payload) {
        Set<WebSocketSession> sessions = sessionsByUserId.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        TextMessage textMessage;
        try {
            textMessage = new TextMessage(objectMapper.writeValueAsString(payload));
        } catch (JacksonException e) {
            log.error("Falha ao serializar mensagem de chat para usuário {}", userId, e);
            return;
        }

        for (WebSocketSession ws : sessions) {
            if (!ws.isOpen()) {
                removeSession(userId, ws);
                continue;
            }
            try {
                synchronized (ws) {
                    if (ws.isOpen()) {
                        ws.sendMessage(textMessage);
                    }
                }
            } catch (IOException e) {
                log.warn("Falha ao enviar mensagem para sessão {} do usuário {}; removendo sessão", ws.getId(), userId, e);
                removeSession(userId, ws);
            }
        }
    }

    private void removeSession(Long userId, WebSocketSession session) {
        Set<WebSocketSession> sessions = sessionsByUserId.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                sessionsByUserId.remove(userId);
            }
        }
    }

    private String resolveSenderName(Long senderId) {
        return studentRepository.findById(senderId)
            .map(Student::getName)
            .orElse("Estudante #" + senderId);
    }

    // transmite evento aos membros do grupo
    public void broadcastToGroupMembers(Collection<Long> memberIds, StudyGroupChatEventDTO event){
        if(memberIds == null || memberIds.isEmpty()) return;
        
        for(Long memberId : memberIds){
            sendToUser(memberId, event);
        }
    }
}