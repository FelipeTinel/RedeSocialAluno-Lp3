package com.redesocial.backend.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequestDTO(
    @NotBlank(message = "O conteúdo da postagem não pode estar vazio")
    @Size(max = 500, message = "A postagem deve ter no máximo 500 caracteres")
    String content,

    @Size(max = 500, message = "A URL da imagem deve ter no máximo 500 caracteres")
    String imageUrl
) {
}
