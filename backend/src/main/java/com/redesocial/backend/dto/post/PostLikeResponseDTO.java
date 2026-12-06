package com.redesocial.backend.dto.post;

public record PostLikeResponseDTO(
    Long postId,
    long likesCount,
    boolean likedByMe
) {
}
