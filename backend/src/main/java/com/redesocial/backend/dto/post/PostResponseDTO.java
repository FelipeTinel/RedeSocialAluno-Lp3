package com.redesocial.backend.dto.post;

import java.time.LocalDateTime;

import com.redesocial.backend.dto.student.StudentSummaryDTO;

public record PostResponseDTO(
    Long id,
    String content,
    String imageUrl,
    StudentSummaryDTO author,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
