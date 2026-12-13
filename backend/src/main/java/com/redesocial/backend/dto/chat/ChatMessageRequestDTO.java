package com.redesocial.backend.dto.chat;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;

public record ChatMessageRequestDTO(
    @NotNull ChatMessageType type,
    @NotNull @Positive Long targetId,
    @NotBlank String content
) {}