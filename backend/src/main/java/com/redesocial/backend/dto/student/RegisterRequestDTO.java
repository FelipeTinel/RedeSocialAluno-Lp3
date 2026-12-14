package com.redesocial.backend.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
    @NotBlank(message = "O estudante deve estar matriculado")
    @Size(max = 120, message = "O campo de matrícula não pode ter mais de 120 caracteres")
    String registration,

    @NotBlank(message = "O nome não pode estar vazio")
    @Size(max = 120, message = "O nome não pode ter mais de 120 caracteres")
    String name,

    @NotBlank(message = "O email não pode estar vazio")
    @Size(max = 160, message = "O email não pode ter mais de 160 caracteres")
    @Email(message = "O campo tem que ser um email")
    String email,

    @NotBlank(message = "A senha não pode estar vazia")
    @Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres")
    String password,

    @NotBlank(message = "O estudante deve estar em algum curso")
    @Size(max = 120, message = "O nome do curso não deve ultrapassar 120 caracteres")
    String course,

    @NotNull(message = "O campo semestre não pode estar vazio")
    @Min(value = 1, message = "O número mínimo de semestres é 1")
    @Max(value = 20, message = "O número máximo de semestres é 20")
    Integer semester
) {
}
