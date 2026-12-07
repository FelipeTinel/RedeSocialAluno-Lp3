package com.redesocial.backend.dto.post;

import java.time.LocalDateTime;

import com.redesocial.backend.dto.student.StudentSummaryDTO;

public record PostResponseDTO(
    Long id,
    String content,
    String imageUrl,
    StudentSummaryDTO author,
    long likesCount,
    long commentsCount,
    boolean likedByMe,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
