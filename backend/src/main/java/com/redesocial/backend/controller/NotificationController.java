package com.redesocial.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.dto.post.NotificationResponseDTO;
import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.NotificationService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/notifications")
@Validated
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // lista notificações paginadas
    @GetMapping
    public ResponseEntity<Page<NotificationResponseDTO>> list(
        @AuthenticationPrincipal StudentUserDetails user,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(notificationService.listForStudent(user.getId(), pageable));
    }

    // conta notificações não lidas
    @GetMapping("/unread-count")
    public ResponseEntity<Long> countUnread(@AuthenticationPrincipal StudentUserDetails user) {
        return ResponseEntity.ok(notificationService.countUnread(user.getId()));
    }

    // marca notificação como lida
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
        @PathVariable @Positive Long id,
        @AuthenticationPrincipal StudentUserDetails user
    ) {
        notificationService.markAsRead(id, user.getId());
        return ResponseEntity.noContent().build();
    }

    // marca todas como lidas
    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal StudentUserDetails user) {
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.noContent().build();
    }
}
