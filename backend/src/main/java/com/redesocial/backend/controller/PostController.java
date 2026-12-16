package com.redesocial.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.post.PostResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.PostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts")
@Validated
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // lista postagens paginadas
    @GetMapping
    public ResponseEntity<Page<PostResponseDTO>> list(
        @RequestParam(required = false) @Positive Long authorId,
        @AuthenticationPrincipal StudentUserDetails user,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Long currentStudentId = user != null ? user.getId() : null;
        Page<PostResponseDTO> posts;
        if (authorId != null) {
            posts = postService.findByAuthor(authorId, currentStudentId, pageable);
        } else {
            posts = postService.findAll(currentStudentId, pageable);
        }
        return ResponseEntity.ok(posts);
    }

    // busca postagem por id
    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDTO> findById(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        Long currentStudentId = user != null ? user.getId() : null;
        return ResponseEntity.ok(postService.findById(id, currentStudentId));
    }

    // cria nova postagem
    @PostMapping
    public ResponseEntity<PostResponseDTO> create(
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid PostRequestDTO dto
    ) {
        PostResponseDTO created = postService.create(user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // atualiza postagem existente
    @PutMapping("/{id}")
    public ResponseEntity<PostResponseDTO> update(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid PostRequestDTO dto
    ) {
        PostResponseDTO updated = postService.update(id, user.getId(), dto);
        return ResponseEntity.ok(updated);
    }

    // exclui postagem
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        postService.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}
