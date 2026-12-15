package com.redesocial.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.PostReport;

@Repository
public interface PostReportRepository extends JpaRepository<PostReport, Long> {

    boolean existsByPostIdAndReporterId(Long postId, Long reporterId);

    long countByPostId(Long postId);
}
