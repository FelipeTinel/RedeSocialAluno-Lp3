package com.redesocial.backend.dto.student;

public record AuthResponseDTO(
    String accessToken,
    StudentSummaryDTO student
) {
}
