package com.redesocial.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.studygroup.StudyGroupMessageRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMessageResponseDTO;
import com.redesocial.backend.service.JwtService;
import com.redesocial.backend.service.StudyGroupMessageService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/study-groups/{groupId}/messages")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class StudyGroupMessageController {
    private final StudyGroupMessageService messageService;
    private final JwtService jwtService;

    public StudyGroupMessageController(StudyGroupMessageService messageService, JwtService jwtService) {
        this.messageService = messageService;
        this.jwtService = jwtService;
    }

    @GetMapping
    public ResponseEntity<List<StudyGroupMessageResponseDTO>> list(
        @PathVariable @Positive Long groupId,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        return ResponseEntity.ok(messageService.listByGroup(groupId, studentId));
    }

    @PostMapping
    public ResponseEntity<StudyGroupMessageResponseDTO> send(
        @PathVariable @Positive Long groupId,
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody @Valid StudyGroupMessageRequestDTO dto
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        StudyGroupMessageResponseDTO created = messageService.sendMessage(groupId, studentId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long groupId,
        @PathVariable @Positive Long messageId,
        @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        Long studentId = jwtService.extractStudentId(authHeader);
        messageService.deleteMessage(groupId, messageId, studentId);
        return ResponseEntity.noContent().build();
    }
}
