package com.redesocial.backend.controller;

import com.redesocial.backend.security.StudentUserDetails;
import com.redesocial.backend.service.FollowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students/{targetId}/follow")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @PostMapping
    public ResponseEntity<Void> follow(@PathVariable Long targetId,
                                       @AuthenticationPrincipal StudentUserDetails me) {
        followService.follow(me.getId(), targetId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> unfollow(@PathVariable Long targetId,
                                         @AuthenticationPrincipal StudentUserDetails me) {
        followService.unfollow(me.getId(), targetId);
        return ResponseEntity.noContent().build();
    }
}