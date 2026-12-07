package com.redesocial.backend.dto.post;

import java.time.LocalDateTime;

import com.redesocial.backend.dto.student.StudentSummaryDTO;

public record CommentResponseDTO(
    Long id,
    Long postId,
    String content,
    StudentSummaryDTO author,
    LocalDateTime createdAt
) {
}
