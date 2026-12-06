package com.redesocial.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.PostLike;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    boolean existsByPostIdAndStudentId(Long postId, Long studentId);
    Optional<PostLike> findByPostIdAndStudentId(Long postId, Long studentId);
    long countByPostId(Long postId);
}
