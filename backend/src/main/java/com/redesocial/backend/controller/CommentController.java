package com.redesocial.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.CommentRequestDTO;
import com.redesocial.backend.dto.post.CommentResponseDTO;
import com.redesocial.backend.service.CommentService;
import com.redesocial.backend.service.JwtService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class CommentController {

    private final CommentService commentService;
    private final JwtService jwtService;

    public CommentController(CommentService commentService, JwtService jwtService) {
        this.commentService = commentService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public ResponseEntity<List<CommentResponseDTO>> list(@PathVariable @Positive Long postId) {
        return ResponseEntity.ok(commentService.listByPost(postId));
    }

    @PostMapping
    public ResponseEntity<CommentResponseDTO> create(
        @PathVariable @Positive Long postId,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid CommentRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        CommentResponseDTO created = commentService.create(postId, studentId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long postId,
        @PathVariable @Positive Long commentId,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        commentService.delete(postId, commentId, studentId);
        return ResponseEntity.noContent().build();
    }
}
