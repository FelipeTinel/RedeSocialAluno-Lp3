package com.redesocial.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.StudyGroup;

@Repository 
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {
    Page<StudyGroup> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<StudyGroup> findBySubjectContainingIgnoreCaseOrderByCreatedAtDesc(String subject, Pageable pageable);
    Page<StudyGroup> findByMembersIdOrderByCreatedAtDesc(Long studentId, Pageable pageable);
    boolean existsByIdAndMembersId(Long id, Long studentId);
}
