package com.redesocial.backend.dto.student;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StudentProfileResponseDTO(
    Long id,
    String registration,
    String name,
    String email,
    String course,
    Integer semester,
    String bio,
    String avatarUrl,
    Integer followersCount,
    Integer followingCount,
    @JsonProperty("isFollowing") boolean isFollowing
) {
}
