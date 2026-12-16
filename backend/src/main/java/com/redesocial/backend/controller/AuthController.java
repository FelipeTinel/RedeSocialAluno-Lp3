package com.redesocial.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.student.AuthResponseDTO;
import com.redesocial.backend.dto.student.LoginRequestDTO;
import com.redesocial.backend.dto.student.RegisterRequestDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // cadastra novo estudante
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(
        @RequestBody @Valid RegisterRequestDTO dto,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        AuthResponseDTO authResponse = authService.register(dto, request, response);
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    // autentica estudante na sessão
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
        @RequestBody @Valid LoginRequestDTO dto,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        AuthResponseDTO authResponse = authService.login(dto, request, response);
        return ResponseEntity.ok(authResponse);
    }

    // retorna usuário autenticado
    @GetMapping("/me")
    public ResponseEntity<AuthResponseDTO> me(@AuthenticationPrincipal StudentUserDetails user) {
        return ResponseEntity.ok(authService.me(user));
    }
}