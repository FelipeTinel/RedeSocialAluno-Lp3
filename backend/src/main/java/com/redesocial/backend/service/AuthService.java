package com.redesocial.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.redesocial.backend.dto.student.AuthResponseDTO;
import com.redesocial.backend.dto.student.LoginRequestDTO;
import com.redesocial.backend.dto.student.RegisterRequestDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.security.StudentUserDetails;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthService(
        StudentRepository studentRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        SecurityContextRepository securityContextRepository
    ) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    public AuthResponseDTO register(
        RegisterRequestDTO dto,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        if (studentRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email já cadastrado");
        }
        if (studentRepository.existsByRegistration(dto.registration())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Matrícula já cadastrada");
        }

        Student student = new Student();
        student.setRegistration(dto.registration());
        student.setName(dto.name());
        student.setEmail(dto.email());
        student.setPasswordHash(passwordEncoder.encode(dto.password()));
        student.setCourse(dto.course());
        student.setSemester(dto.semester());

        Student saved = studentRepository.save(student);

        authenticateAndSaveSession(dto.email(), dto.password(), request, response);

        return new AuthResponseDTO(toSummary(saved));
    }

    public AuthResponseDTO login(
        LoginRequestDTO dto,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        StudentUserDetails user = authenticateAndSaveSession(
            dto.email(),
            dto.password(),
            request,
            response
        );

        Student student = studentRepository.findById(user.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        return new AuthResponseDTO(toSummary(student));
    }

    public AuthResponseDTO me(StudentUserDetails user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão não autenticada");
        }

        Student student = studentRepository.findById(user.getId())
            .filter(s -> s.getDeletedAt() == null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        return new AuthResponseDTO(toSummary(student));
    }

    private StudentUserDetails authenticateAndSaveSession(
        String email,
        String rawPassword,
        HttpServletRequest request,
        HttpServletResponse response
    ) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, rawPassword)
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            return (StudentUserDetails) authentication.getPrincipal();
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }
    }

    private StudentSummaryDTO toSummary(Student student) {
        return new StudentSummaryDTO(
            student.getId(),
            student.getRegistration(),
            student.getName(),
            student.getEmail(),
            student.getCourse(),
            student.getSemester(),
            student.getAvatarUrl()
        );
    }
}