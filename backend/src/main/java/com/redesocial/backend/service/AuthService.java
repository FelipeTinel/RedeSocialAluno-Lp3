package com.redesocial.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.redesocial.backend.dto.student.AuthResponseDTO;
import com.redesocial.backend.dto.student.LoginRequestDTO;
import com.redesocial.backend.dto.student.RegisterRequestDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.StudentRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(StudentRepository studentRepository, JwtService jwtService) {
        this.studentRepository = studentRepository;
        this.jwtService = jwtService;
    }

    public AuthResponseDTO register(RegisterRequestDTO dto) {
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

        String token = jwtService.generateToken(saved);

        return new AuthResponseDTO(token, toSummary(saved));
    }

    public AuthResponseDTO login(LoginRequestDTO dto) {
        Student student = studentRepository.findByEmailAndDeletedAtIsNull(dto.email())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!passwordEncoder.matches(dto.password(), student.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        String token = jwtService.generateToken(student);

        return new AuthResponseDTO(token, toSummary(student));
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