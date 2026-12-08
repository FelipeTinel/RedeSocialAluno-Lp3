package com.redesocial.backend.controller;

import java.util.List;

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

import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMembershipResponseDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupResponseDTO;
import com.redesocial.backend.service.JwtService;
import com.redesocial.backend.service.StudyGroupService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/study-groups")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class StudyGroupController {

    private final StudyGroupService studyGroupService;
    private final JwtService jwtService;

    public StudyGroupController(StudyGroupService studyGroupService, JwtService jwtService) {
        this.studyGroupService = studyGroupService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public ResponseEntity<Page<StudyGroupResponseDTO>> list(
        @RequestParam(required = false) String subject,
        @RequestParam(required = false) @Positive Long memberId,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Long currentStudentId = jwtService.extractStudentIdOptional(authHeader);
        Page<StudyGroupResponseDTO> groups;
        if (memberId != null) {
            groups = studyGroupService.findByMember(memberId, currentStudentId, pageable);
        } else {
            groups = studyGroupService.findAll(currentStudentId, subject, pageable);
        }
        return ResponseEntity.ok(groups);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyGroupResponseDTO> findById(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long currentStudentId = jwtService.extractStudentIdOptional(authHeader);
        return ResponseEntity.ok(studyGroupService.findById(id, currentStudentId));
    }

    @PostMapping
    public ResponseEntity<StudyGroupResponseDTO> create(
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid StudyGroupRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        StudyGroupResponseDTO created = studyGroupService.create(studentId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudyGroupResponseDTO> update(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid StudyGroupRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        StudyGroupResponseDTO updated = studyGroupService.update(id, studentId, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        studyGroupService.delete(id, studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<StudentSummaryDTO>> listMembers(
        @PathVariable @Positive Long id
    ) {
        return ResponseEntity.ok(studyGroupService.listMembers(id));
    }

    @GetMapping("/{id}/membership")
    public ResponseEntity<StudyGroupMembershipResponseDTO> getMembership(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long currentStudentId = jwtService.extractStudentIdOptional(authHeader);
        return ResponseEntity.ok(studyGroupService.getMembership(id, currentStudentId));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<StudyGroupResponseDTO> joinGroup(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        StudyGroupResponseDTO updated = studyGroupService.joinGroup(id, studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(updated);
    }

    @DeleteMapping("/{id}/members")
    public ResponseEntity<StudyGroupResponseDTO> leaveGroup(
        @PathVariable @Positive Long id,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        StudyGroupResponseDTO updated = studyGroupService.leaveGroup(id, studentId);
        return ResponseEntity.ok(updated);
    }
}
