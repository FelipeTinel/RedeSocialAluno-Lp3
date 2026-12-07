package com.redesocial.backend.dto.studygroup;

import java.time.LocalDateTime;

import com.redesocial.backend.dto.student.StudentSummaryDTO;

public record StudyGroupResponseDTO(
    Long id,
    String name,
    String subject,
    String description,
    String imageUrl,
    StudentSummaryDTO creator,
    long membersCount,
    boolean joinedByMe,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}