package com.redesocial.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.Post;

@Repository 
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByHiddenFalseOrderByCreatedAtDesc(Pageable pageable);
    Page<Post> findByAuthorIdAndHiddenFalseOrderByCreatedAtDesc(Long authorId, Pageable pageable);
    Page<Post> findByStudyGroupIdAndHiddenFalseOrderByCreatedAtDesc(Long studyGroupId, Pageable pageable);

    @Query("""
        SELECT p FROM Post p
        WHERE p.hidden = false
          AND (
              p.author.id = :studentId
              OR p.author.id IN (
                  SELECT f.followed.id FROM Follow f WHERE f.follower.id = :studentId
              )
              OR (
                  p.studyGroup IS NOT NULL
                  AND EXISTS (
                      SELECT 1 FROM StudyGroup sg
                      JOIN sg.members m
                      WHERE sg.id = p.studyGroup.id AND m.id = :studentId
                  )
              )
          )
        ORDER BY p.createdAt DESC
    """)
    Page<Post> findFeedForStudent(@Param("studentId") Long studentId, Pageable pageable);
}
