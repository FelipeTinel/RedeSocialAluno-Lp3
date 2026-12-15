package com.redesocial.backend.dto.post;

public record PostReportResponseDTO(
    Long postId,
    long reportsCount,
    boolean hidden
) {}
