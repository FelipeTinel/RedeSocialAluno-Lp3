package com.redesocial.backend.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.StudyGroup;

import jakarta.persistence.LockModeType;

@Repository 
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {
    Page<StudyGroup> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<StudyGroup> findBySubjectContainingIgnoreCaseOrderByCreatedAtDesc(String subject, Pageable pageable);
    Page<StudyGroup> findByMembersIdOrderByCreatedAtDesc(Long studentId, Pageable pageable);
    boolean existsByIdAndMembersId(Long id, Long studentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from StudyGroup g where g.id = :id")
    Optional<StudyGroup> findByIdForUpdate(@Param("id") Long id);
}
