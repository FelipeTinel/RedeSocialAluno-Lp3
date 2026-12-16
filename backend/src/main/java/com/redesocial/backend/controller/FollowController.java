package com.redesocial.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.FollowService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/students/{targetId}/followers")
@Validated
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    // segue outro estudante
    @PostMapping
    public ResponseEntity<Void> follow(
        @PathVariable @Positive Long targetId,
        @AuthenticationPrincipal StudentUserDetails me
    ) {
        followService.follow(me.getId(), targetId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // deixa de seguir estudante
    @DeleteMapping
    public ResponseEntity<Void> unfollow(
        @PathVariable @Positive Long targetId,
        @AuthenticationPrincipal StudentUserDetails me
    ) {
        followService.unfollow(me.getId(), targetId);
        return ResponseEntity.noContent().build();
    }
}
