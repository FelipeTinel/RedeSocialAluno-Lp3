package com.redesocial.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupChatEventDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMessageRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMessageResponseDTO;
import com.redesocial.backend.exception.ForbiddenActionException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.model.StudyGroup;
import com.redesocial.backend.model.StudyGroupMessage;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.repository.StudyGroupMessageRepository;
import com.redesocial.backend.repository.StudyGroupRepository;
import com.redesocial.backend.websocket.ChatWebSocketHandler;

@Service
public class StudyGroupMessageService {

    private final StudyGroupMessageRepository messageRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final StudentRepository studentRepository;
    private final ChatWebSocketHandler chatWebSocketHandler;

    public StudyGroupMessageService(
        StudyGroupMessageRepository messageRepository,
        StudyGroupRepository studyGroupRepository,
        StudentRepository studentRepository, ChatWebSocketHandler chatWebSocketHandler
    ) {
        this.messageRepository = messageRepository;
        this.studyGroupRepository = studyGroupRepository;
        this.studentRepository = studentRepository;
        this.chatWebSocketHandler = chatWebSocketHandler;
    }

    @Transactional(readOnly = true)
    public List<StudyGroupMessageResponseDTO> listByGroup(Long groupId, Long currentStudentId) {
        findGroupOrThrow(groupId);

        // exige ser membro do grupo
        if (!studyGroupRepository.existsByIdAndMembersId(groupId, currentStudentId)) {
            throw new ForbiddenActionException("Apenas membros podem visualizar o chat deste grupo");
        }

        return messageRepository.findByStudyGroupIdOrderByCreatedAtAsc(groupId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public StudyGroupMessageResponseDTO sendMessage(Long groupId, Long senderId, StudyGroupMessageRequestDTO dto) {
        StudyGroup group = findGroupOrThrow(groupId);
        // valida remetente ativo
        Student sender = studentRepository.findById(senderId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(StudentNotFoundException::new);

        // exige ser membro do grupo
        if (!studyGroupRepository.existsByIdAndMembersId(groupId, senderId)) {
            throw new ForbiddenActionException("Apenas membros podem enviar mensagens neste grupo");
        }

        StudyGroupMessage message = new StudyGroupMessage();
        message.setContent(dto.content().trim());
        message.setStudyGroup(group);
        message.setSender(sender);

        StudyGroupMessage saved = messageRepository.save(message);
        StudyGroupMessageResponseDTO response = toResponse(saved);

        List<Long> memberIds = group.getMembers().stream()
            .map(Student::getId)
            .toList();

        // envia mensagem via WebSocket
        chatWebSocketHandler.broadcastToGroupMembers(
            memberIds,
            StudyGroupChatEventDTO.created(response)
        );

        return response;
    }

    @Transactional
    public void deleteMessage(Long groupId, Long messageId, Long currentStudentId) {
        StudyGroupMessage message = messageRepository.findById(messageId)
            .orElseThrow(() -> new ResourceNotFoundException("Mensagem não encontrada"));

        // valida vínculo com o grupo
        if (!message.getStudyGroup().getId().equals(groupId)) {
            throw new ResourceNotFoundException("Mensagem não encontrada neste grupo");
        }

        boolean isSender = message.getSender().getId().equals(currentStudentId);
        boolean isGroupCreator = message.getStudyGroup().getCreator().getId().equals(currentStudentId);

        // exige ser autor ou criador
        if (!isSender && !isGroupCreator) {
            throw new ForbiddenActionException(
                "Apenas o autor da mensagem ou o criador do grupo pode excluir esta mensagem"
            );
        }

        List<Long> memberIds = message.getStudyGroup().getMembers().stream()
            .map(Student::getId)
            .toList();

        messageRepository.delete(message);

        // notifica exclusão via WebSocket
        chatWebSocketHandler.broadcastToGroupMembers(
            memberIds,
            StudyGroupChatEventDTO.deleted(groupId, messageId)
        );
    }

    private StudyGroup findGroupOrThrow(Long groupId) {
        return studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Grupo de estudo não encontrado"));
    }

    private StudyGroupMessageResponseDTO toResponse(StudyGroupMessage message) {
        Student sender = message.getSender();
        StudentSummaryDTO senderSummary = new StudentSummaryDTO(
            sender.getId(),
            sender.getName(),
            sender.getEmail(),
            sender.getCourse(),
            sender.getSemester(),
            sender.getAvatarUrl(),
            sender.getBannerColor()
        );

        return new StudyGroupMessageResponseDTO(
            message.getId(),
            message.getStudyGroup().getId(),
            message.getContent(),
            senderSummary,
            message.getCreatedAt()
        );
    }
}
