package com.redesocial.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostLikeResponseDTO;
import com.redesocial.backend.service.JwtService;
import com.redesocial.backend.service.PostLikeService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class PostLikeController {

    private final PostLikeService postLikeService;
    private final JwtService jwtService;

    public PostLikeController(PostLikeService postLikeService, JwtService jwtService) {
        this.postLikeService = postLikeService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<PostLikeResponseDTO> like(
        @PathVariable @Positive Long postId,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        PostLikeResponseDTO response = postLikeService.like(postId, studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping
    public ResponseEntity<PostLikeResponseDTO> unlike(
        @PathVariable @Positive Long postId,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        PostLikeResponseDTO response = postLikeService.unlike(postId, studentId);
        return ResponseEntity.ok(response);
    }
}
