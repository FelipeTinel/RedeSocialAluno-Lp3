package com.redesocial.backend.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
    @NotBlank(message = "O email não pode estar vazio")
    @Email(message = "O campo tem que ser um email")
    String email,

    @NotBlank(message = "A senha não pode estar vazia")
    String password
) {
}
