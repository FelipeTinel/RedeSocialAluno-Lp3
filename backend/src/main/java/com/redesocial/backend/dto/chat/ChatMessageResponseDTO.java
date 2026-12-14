package com.redesocial.backend.dto.chat;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChatMessageResponseDTO(
    @Positive Long id,
    @NotNull ChatMessageType type,
    @Positive @NotNull Long senderId,
    @NotBlank String senderName,
    @NotNull Long targetId,
    @NotBlank String content,
    @NotNull LocalDateTime sentAt
) {

    public static ChatMessageResponseDTO fromDirect(
            Long senderId,
            String senderName,
            Long recipientId,
            String content
    ) {
        return new ChatMessageResponseDTO(
            null,
            ChatMessageType.DIRECT,
            senderId,
            senderName,
            recipientId,
            content,
            LocalDateTime.now()
        );
    }

    public static ChatMessageResponseDTO fromGroup(
            Long senderId,
            String senderName,
            Long groupId,
            String content
    ) {
        return new ChatMessageResponseDTO(
            null,
            ChatMessageType.GROUP,
            senderId,
            senderName,
            groupId,
            content,
            LocalDateTime.now()
        );
    }
}