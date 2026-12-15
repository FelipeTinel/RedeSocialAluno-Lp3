package com.redesocial.backend.dto.student;

//import com.fasterxml.jackson.annotation.JsonProperty;

public record StudentProfileDTO(
    Long id,
    String registration,
    String name,
    String email,
    String course,
    Integer semester,
    String avatarUrl,
    String bio,
    Integer followersCount,
    Integer followingCount,
    boolean isFollowing,
    boolean isMe
) {}