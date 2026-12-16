package com.redesocial.backend.controller;

import java.util.List;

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

import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMembershipResponseDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.StudyGroupService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/study-groups")
@Validated
public class StudyGroupController {

    private final StudyGroupService studyGroupService;

    public StudyGroupController(StudyGroupService studyGroupService) {
        this.studyGroupService = studyGroupService;
    }

    // lista grupos de estudo paginados
    @GetMapping
    public ResponseEntity<Page<StudyGroupResponseDTO>> list(
        @RequestParam(required = false) String subject,
        @RequestParam(required = false) @Positive Long memberId,
        @AuthenticationPrincipal StudentUserDetails user,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Long currentStudentId = user != null ? user.getId() : null;
        Page<StudyGroupResponseDTO> groups;
        if (memberId != null) {
            groups = studyGroupService.findByMember(memberId, currentStudentId, pageable);
        } else {
            groups = studyGroupService.findAll(currentStudentId, subject, pageable);
        }
        return ResponseEntity.ok(groups);
    }

    // busca grupo por id
    @GetMapping("/{id}")
    public ResponseEntity<StudyGroupResponseDTO> findById(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        Long currentStudentId = user != null ? user.getId() : null;
        return ResponseEntity.ok(studyGroupService.findById(id, currentStudentId));
    }

    // cria novo grupo de estudo
    @PostMapping
    public ResponseEntity<StudyGroupResponseDTO> create(
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid StudyGroupRequestDTO dto
    ) {
        StudyGroupResponseDTO created = studyGroupService.create(user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // atualiza grupo de estudo
    @PutMapping("/{id}")
    public ResponseEntity<StudyGroupResponseDTO> update(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid StudyGroupRequestDTO dto
    ) {
        StudyGroupResponseDTO updated = studyGroupService.update(id, user.getId(), dto);
        return ResponseEntity.ok(updated);
    }

    // exclui grupo de estudo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        studyGroupService.delete(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    // lista membros do grupo
    @GetMapping("/{id}/members")
    public ResponseEntity<List<StudentSummaryDTO>> listMembers(
        @PathVariable @Positive Long id
    ) {
        return ResponseEntity.ok(studyGroupService.listMembers(id));
    }

    // consulta vínculo do usuário no grupo
    @GetMapping("/{id}/membership")
    public ResponseEntity<StudyGroupMembershipResponseDTO> getMembership(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        Long currentStudentId = user != null ? user.getId() : null;
        return ResponseEntity.ok(studyGroupService.getMembership(id, currentStudentId));
    }

    // entra no grupo de estudo
    @PostMapping("/{id}/members")
    public ResponseEntity<StudyGroupResponseDTO> joinGroup(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        StudyGroupResponseDTO updated = studyGroupService.joinGroup(id, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(updated);
    }

    // sai do grupo de estudo
    @DeleteMapping("/{id}/members")
    public ResponseEntity<StudyGroupResponseDTO> leaveGroup(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        StudyGroupResponseDTO updated = studyGroupService.leaveGroup(id, user.getId());
        return ResponseEntity.ok(updated);
    }
}
