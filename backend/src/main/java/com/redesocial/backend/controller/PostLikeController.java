package com.redesocial.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostLikeResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.PostLikeService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
@Validated
public class PostLikeController {

    private final PostLikeService postLikeService;

    public PostLikeController(PostLikeService postLikeService) {
        this.postLikeService = postLikeService;
    }

    // curte postagem
    @PostMapping
    public ResponseEntity<PostLikeResponseDTO> like(
        @PathVariable @Positive Long postId,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        PostLikeResponseDTO response = postLikeService.like(postId, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // remove curtida da postagem
    @DeleteMapping
    public ResponseEntity<PostLikeResponseDTO> unlike(
        @PathVariable @Positive Long postId,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        PostLikeResponseDTO response = postLikeService.unlike(postId, user.getId());
        return ResponseEntity.ok(response);
    }
}
