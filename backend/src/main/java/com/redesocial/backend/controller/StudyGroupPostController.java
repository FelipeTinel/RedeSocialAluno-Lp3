package com.redesocial.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupPostResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.StudyGroupPostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/study-groups/{groupId}/posts")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class StudyGroupPostController {

    private final StudyGroupPostService studyGroupPostService;

    public StudyGroupPostController(StudyGroupPostService studyGroupPostService) {
        this.studyGroupPostService = studyGroupPostService;
    }

    @GetMapping
    public ResponseEntity<Page<StudyGroupPostResponseDTO>> list(
        @PathVariable @Positive Long groupId,
        @AuthenticationPrincipal StudentUserDetails user,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Long currentStudentId = user != null ? user.getId() : null;
        return ResponseEntity.ok(studyGroupPostService.listByGroup(groupId, currentStudentId, pageable));
    }

    @PostMapping
    public ResponseEntity<StudyGroupPostResponseDTO> create(
        @PathVariable @Positive Long groupId,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid PostRequestDTO dto
    ) {
        StudyGroupPostResponseDTO created = studyGroupPostService.createInGroup(groupId, user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
