package com.redesocial.backend.dto.studygroup;

import java.time.LocalDateTime;

import com.redesocial.backend.dto.student.StudentSummaryDTO;

public record StudyGroupMessageResponseDTO(
    Long id,
    Long studyGroupId,
    String content,
    StudentSummaryDTO sender,
    LocalDateTime createdAt
) {}
