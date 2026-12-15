package com.redesocial.backend.controller;

import com.redesocial.backend.dto.student.StudentProfileResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.StudentProfileService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentProfileController {

    private final StudentProfileService service;

    public StudentProfileController(StudentProfileService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public StudentProfileResponseDTO me(@AuthenticationPrincipal StudentUserDetails me) {
        return service.getProfile(me.getId(), me.getId());
    }

    @GetMapping("/{id}")
    public StudentProfileResponseDTO byId(@PathVariable Long id,
                                          @AuthenticationPrincipal StudentUserDetails me) {
        return service.getProfile(id, me == null ? null : me.getId());
    }
}