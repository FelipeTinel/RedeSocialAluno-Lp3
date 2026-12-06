package com.redesocial.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.post.PostResponseDTO;
import com.redesocial.backend.service.JwtService;
import com.redesocial.backend.service.PostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class PostController {

    private final PostService postService;
    private final JwtService jwtService;

    public PostController(PostService postService, JwtService jwtService) {
        this.postService = postService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public ResponseEntity<Page<PostResponseDTO>> list(
        @RequestParam(required = false) @Positive Long authorId,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Long currentStudentId = jwtService.extractStudentIdOptional(authHeader);
        Page<PostResponseDTO> posts;
        if (authorId != null) {
            posts = postService.findByAuthor(authorId, currentStudentId, pageable);
        } else {
            posts = postService.findAll(currentStudentId, pageable);
        }
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponseDTO> findById(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long currentStudentId = jwtService.extractStudentIdOptional(authHeader);
        return ResponseEntity.ok(postService.findById(id, currentStudentId));
    }

    @PostMapping
    public ResponseEntity<PostResponseDTO> create(
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid PostRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        PostResponseDTO created = postService.create(studentId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponseDTO> update(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid PostRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        PostResponseDTO updated = postService.update(id, studentId, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        postService.delete(id, studentId);
        return ResponseEntity.noContent().build();
    }
}
