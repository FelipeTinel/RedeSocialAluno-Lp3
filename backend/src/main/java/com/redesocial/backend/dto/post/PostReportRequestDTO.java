package com.redesocial.backend.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostReportRequestDTO(
    @NotBlank(message = "Informe o motivo da denúncia")
    @Size(min = 5, max = 300, message = "O motivo deve ter entre 5 e 300 caracteres")
    String reason
) {}
