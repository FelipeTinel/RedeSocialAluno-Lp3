package com.redesocial.backend.dto.studygroup;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupRequestDTO(
    @NotBlank(message = "O nome do grupo não pode estar vazio")
    @Size(max = 120, message = "O nome do grupo deve ter no máximo 120 caracteres")
    String name,

    @NotBlank(message = "A disciplina não pode estar vazia")
    @Size(max = 120, message = "A disciplina deve ter no máximo 120 caracteres")
    String subject,

    @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
    String description,

    @Size(max = 500, message = "A URL da imagem deve ter no máximo 500 caracteres")
    String imageUrl
) {
}