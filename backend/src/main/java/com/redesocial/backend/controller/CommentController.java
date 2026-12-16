package com.redesocial.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.CommentRequestDTO;
import com.redesocial.backend.dto.post.CommentResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.CommentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@Validated
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // lista comentários da postagem
    @GetMapping
    public ResponseEntity<List<CommentResponseDTO>> list(@PathVariable @Positive Long postId) {
        return ResponseEntity.ok(commentService.listByPost(postId));
    }

    // cria novo comentário
    @PostMapping
    public ResponseEntity<CommentResponseDTO> create(
        @PathVariable @Positive Long postId,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid CommentRequestDTO dto
    ) {
        CommentResponseDTO created = commentService.create(postId, user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // exclui comentário da postagem
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long postId,
        @PathVariable @Positive Long commentId,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        commentService.delete(postId, commentId, user.getId());
        return ResponseEntity.noContent().build();
    }
}
