package com.redesocial.backend.dto.studygroup;

public record StudyGroupMembershipResponseDTO(
    Long groupId,
    long membersCount,
    boolean joinedByMe
) {}