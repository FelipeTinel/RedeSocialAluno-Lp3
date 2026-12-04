package com.redesocial.backend.dto.student;

public record StudentSummaryDTO(
    Long id,
    String registration,
    String name,
    String email,
    String course,
    Integer semester,
    String avatarUrl
) {
}
