package com.redesocial.backend.repository;

import com.redesocial.backend.model.Follow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    boolean existsByFollowerIdAndFollowedId(Long followerId, Long followedId);

    // devolve quantas linhas apagou (0 ou 1)
    long deleteByFollowerIdAndFollowedId(Long followerId, Long followedId);
}