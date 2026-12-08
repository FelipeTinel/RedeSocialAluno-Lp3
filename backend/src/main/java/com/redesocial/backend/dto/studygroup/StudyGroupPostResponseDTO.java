package com.redesocial.backend.dto.studygroup;

import java.time.LocalDateTime;

import com.redesocial.backend.dto.student.StudentSummaryDTO;

public record StudyGroupPostResponseDTO(
    Long id,
    Long studyGroupId,
    String studyGroupName,
    String content,
    String imageUrl,
    StudentSummaryDTO author,
    long likesCount,
    long commentsCount,
    boolean likedByMe,
    LocalDateTime createdAt
) {}