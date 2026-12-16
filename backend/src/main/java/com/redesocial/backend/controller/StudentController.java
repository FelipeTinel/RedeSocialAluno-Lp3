package com.redesocial.backend.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.student.StudentProfileResponseDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.student.StudentUpdateRequestDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.StudentService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/students")
@Validated
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // lista estudantes ativos paginados
    @GetMapping
    public ResponseEntity<Page<StudentSummaryDTO>> list(
        @RequestParam(required=false) String searchTerm,
        @PageableDefault(size = 10) Pageable pageable
    ) {
        Page<StudentSummaryDTO> students = studentService.listActive(searchTerm, pageable);

        return ResponseEntity.ok(students);
    }

    // atualiza perfil do estudante
    @PutMapping("/{id}")
    public ResponseEntity<StudentProfileResponseDTO> update(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid StudentUpdateRequestDTO dto
    ) {
        StudentProfileResponseDTO updated = studentService.update(id, user.getId(), dto);
        return ResponseEntity.ok(updated);
    }

    // exclui conta do estudante
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        HttpServletRequest request,
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        studentService.delete(id, user.getId());

        // encerra sessão após excluir conta
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();

        return ResponseEntity.noContent().build();
    }
}
