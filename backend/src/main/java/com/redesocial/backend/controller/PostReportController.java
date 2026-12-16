package com.redesocial.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostReportRequestDTO;
import com.redesocial.backend.dto.post.PostReportResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.PostReportService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts/{postId}/reports")
@Validated
public class PostReportController {

    private final PostReportService postReportService;

    public PostReportController(PostReportService postReportService) {
        this.postReportService = postReportService;
    }

    // registra denúncia na postagem
    @PostMapping
    public ResponseEntity<PostReportResponseDTO> report(
        @PathVariable @Positive Long postId,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid PostReportRequestDTO dto
    ) {
        PostReportResponseDTO response = postReportService.report(postId, user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
