package com.redesocial.backend.controller;

import com.redesocial.backend.dto.student.StudentProfileResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.StudentProfileService;
import jakarta.validation.constraints.Positive;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@Validated
public class StudentProfileController {

    private final StudentProfileService service;

    public StudentProfileController(StudentProfileService service) {
        this.service = service;
    }

    // busca perfil do usuário logado
    @GetMapping("/me")
    public StudentProfileResponseDTO me(@AuthenticationPrincipal StudentUserDetails me) {
        return service.getProfile(me.getId(), me.getId());
    }

    // busca perfil do estudante
    @GetMapping("/{id}")
    public StudentProfileResponseDTO byId(@PathVariable @Positive Long id,
                                          @AuthenticationPrincipal StudentUserDetails me) {
        return service.getProfile(id, me == null ? null : me.getId());
    }
}