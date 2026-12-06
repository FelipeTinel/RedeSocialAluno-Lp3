package com.redesocial.backend.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequestDTO(
    @NotBlank(message = "O comentário não pode estar vazio")
    @Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres")
    String content
) {
}
