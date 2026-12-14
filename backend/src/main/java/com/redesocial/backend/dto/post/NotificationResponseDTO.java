package com.redesocial.backend.dto.post;

import java.time.LocalDateTime;

import com.redesocial.backend.model.NotificationType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;



public record NotificationResponseDTO(
    @NotNull @Positive Long id,
    @NotNull NotificationType type,
    @NotBlank String actorName,
    String actorAvatarURL,
    @NotNull @Positive Long postID,
    String postPreview,
    boolean read,
    @NotNull LocalDateTime createdAt
) {
}
