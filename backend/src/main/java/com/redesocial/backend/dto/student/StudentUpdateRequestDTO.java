package com.redesocial.backend.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public record StudentUpdateRequestDTO(
    @NotBlank(message="O estudante deve estar matriculado")
    @Size(max=120, message="O campo de matricula não pode ter mais de 120 caracteres")
    String registration,

    @NotBlank(message="O nome não pode estar vazio")
    @Size(max=120, message="O nome não pode ter mais de 120 caracteres")
    String name,
    
    @NotBlank(message="O email não pode estar vazio")
    @Size(max=160, message="O email não pode ter mais de 160 caracteres")
    @Email(message="O campo tem que ser um email")
    String email,

    @Size(max=500, message="O url do avatar não deve ultrapassar 500 caracteres")
    String avatarUrl,

    @Size(max=500, message="A bio não deve ultrapassar 500 caracteres")
    String bio,

    @NotNull(message = "O campo semestre não pode estar vazio")
    @Min(value = 1, message = "O número mínimo de semestres é 1")
    @Max(value = 20, message = "O número máximo de semestres é 20")
    Integer semester,
    
    @NotBlank(message="O estudante deve estar em algum curso")
    @Size(max=120,message="O nome do curso não deve ultrapassar 120 caracteres")
    String course,

    @Size(max=20, message="A cor do banner não deve ultrapassar 20 caracteres")
    @Pattern(regexp = "^$|^#[0-9a-fA-F]{6}$", message = "A cor do banner deve estar no formato hexadecimal (#RRGGBB)")
    String bannerColor
){}