package com.redesocial.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupPostResponseDTO;
import com.redesocial.backend.service.JwtService;
import com.redesocial.backend.service.StudyGroupPostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/study-groups/{groupId}/posts")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class StudyGroupPostController {

    private final StudyGroupPostService studyGroupPostService;
    private final JwtService jwtService;

    public StudyGroupPostController(StudyGroupPostService studyGroupPostService, JwtService jwtService) {
        this.studyGroupPostService = studyGroupPostService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public ResponseEntity<Page<StudyGroupPostResponseDTO>> list(
        @PathVariable @Positive Long groupId,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Long currentStudentId = jwtService.extractStudentIdOptional(authHeader);
        return ResponseEntity.ok(studyGroupPostService.listByGroup(groupId, currentStudentId, pageable));
    }

    @PostMapping
    public ResponseEntity<StudyGroupPostResponseDTO> create(
        @PathVariable @Positive Long groupId,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid PostRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        StudyGroupPostResponseDTO created = studyGroupPostService.createInGroup(groupId, studentId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
