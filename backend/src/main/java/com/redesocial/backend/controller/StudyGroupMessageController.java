package com.redesocial.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.studygroup.StudyGroupMessageRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMessageResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.StudyGroupMessageService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/study-groups/{groupId}/messages")
@Validated
public class StudyGroupMessageController {

    private final StudyGroupMessageService messageService;

    public StudyGroupMessageController(StudyGroupMessageService messageService) {
        this.messageService = messageService;
    }

    // lista mensagens do grupo
    @GetMapping
    public ResponseEntity<List<StudyGroupMessageResponseDTO>> list(
        @PathVariable @Positive Long groupId,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        return ResponseEntity.ok(messageService.listByGroup(groupId, user.getId()));
    }

    // envia mensagem no grupo
    @PostMapping
    public ResponseEntity<StudyGroupMessageResponseDTO> send(
        @PathVariable @Positive Long groupId,
        @AuthenticationPrincipal StudentUserDetails user,
        @RequestBody @Valid StudyGroupMessageRequestDTO dto
    ) {
        StudyGroupMessageResponseDTO created = messageService.sendMessage(groupId, user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // exclui mensagem do grupo
    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> delete(
        @PathVariable @Positive Long groupId,
        @PathVariable @Positive Long messageId,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        messageService.deleteMessage(groupId, messageId, user.getId());
        return ResponseEntity.noContent().build();
    }
}
