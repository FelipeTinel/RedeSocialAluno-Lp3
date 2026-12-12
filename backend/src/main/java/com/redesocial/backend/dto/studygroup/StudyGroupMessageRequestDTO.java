package com.redesocial.backend.dto.studygroup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupMessageRequestDTO(
    @NotBlank(message = "O conteúdo da mensagem não pode estar vazio")
    @Size(max = 1000, message = "A mensagem deve ter no máximo 1000 caracteres")
    String content
) {}
