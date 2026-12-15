package com.redesocial.backend.dto.student;

public record StudentProfileResponseDTO(
    Long id,
    String registration,
    String name,
    String email,
    String course,
    Integer semester,
    String avatarUrl,
    String bio,
    String bannerColor,
    Integer followersCount,
    Integer followingCount,
    boolean isFollowing,
    boolean isMe
) {}