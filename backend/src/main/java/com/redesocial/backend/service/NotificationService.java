package com.redesocial.backend.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.post.NotificationResponseDTO;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Notification;
import com.redesocial.backend.model.NotificationType;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.NotificationRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.websocket.NotificationWebSocketHandler;

@Service
public class NotificationService {

    private static final int POST_PREVIEW_MAX_LENGTH = 80;

    private final NotificationRepository notificationRepository;
    private final StudentRepository studentRepository;
    private final PostRepository postRepository;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    public NotificationService(
        NotificationRepository notificationRepository,
        StudentRepository studentRepository,
        PostRepository postRepository,
        NotificationWebSocketHandler notificationWebSocketHandler
    ) {
        this.notificationRepository = notificationRepository;
        this.studentRepository = studentRepository;
        this.postRepository = postRepository;
        this.notificationWebSocketHandler = notificationWebSocketHandler;
    }

    @Transactional
    public NotificationResponseDTO createAndSend(
        Long recipientId,
        Long actorId,
        Long postId,
        NotificationType type
    ) {
        // ignora autonotificação
        if (recipientId.equals(actorId)) {
            return null;
        }

        Student recipient = studentRepository.findById(recipientId)
            .orElseThrow(StudentNotFoundException::new);
        Student actor = studentRepository.findById(actorId)
            .orElseThrow(StudentNotFoundException::new);
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Postagem não encontrada"));

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setActor(actor);
        notification.setPost(post);
        notification.setType(type);

        Notification saved = notificationRepository.save(notification);
        NotificationResponseDTO dto = toResponseDTO(saved);
        // envia notificação via WebSocket
        notificationWebSocketHandler.sendToStudent(recipientId, dto);
        return dto;
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponseDTO> listForStudent(Long studentId, Pageable pageable) {
        return notificationRepository
            .findByRecipientIdOrderByCreatedAtDesc(studentId, pageable)
            .map(this::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public long countUnread(Long studentId) {
        return notificationRepository.countByRecipientIdAndReadFalse(studentId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long studentId) {
        // valida notificação do destinatário
        Notification notification = notificationRepository
            .findByIdAndRecipientId(notificationId, studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Notificação não encontrada"));

        // marca como lida uma vez
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public int markAllAsRead(Long studentId) {
        // marca todas como lidas
        return notificationRepository.markAllAsReadByRecipientId(studentId, LocalDateTime.now());
    }

    private NotificationResponseDTO toResponseDTO(Notification notification) {
        return new NotificationResponseDTO(
            notification.getId(),
            notification.getType(),
            notification.getActor().getName(),
            notification.getActor().getAvatarUrl(),
            notification.getPost().getId(),
            buildPostPreview(notification.getPost().getContent()),
            notification.isRead(),
            notification.getCreatedAt()
        );
    }

    private String buildPostPreview(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }
        String trimmed = content.trim();
        // limita prévia da postagem
        if (trimmed.length() <= POST_PREVIEW_MAX_LENGTH) {
            return trimmed;
        }
        return trimmed.substring(0, POST_PREVIEW_MAX_LENGTH) + "...";
    }
}
