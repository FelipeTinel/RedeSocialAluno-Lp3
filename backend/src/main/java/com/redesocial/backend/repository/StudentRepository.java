package com.redesocial.backend.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmailAndDeletedAtIsNull(String email);
    boolean existsByEmail(String email);
    boolean existsByRegistration(String registration);
    Optional<Student> findByIdAndDeletedAtIsNull(Long studentId);
    Page<Student> findByDeletedAtIsNullOrderByNameAsc(Pageable page);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByRegistrationAndIdNot(String registration, Long id);
    @Query("""
        SELECT s FROM Student s
        WHERE s.deletedAt IS NULL
        AND (
            LOWER(s.name) LIKE LOWER(CONCAT('%', :term, '%'))
            OR LOWER(s.course) LIKE LOWER(CONCAT('%', :term, '%'))
        )
        ORDER BY s.name ASC
    """)
    Page<Student> searchActive(@Param("term") String term, Pageable pageable);
}

