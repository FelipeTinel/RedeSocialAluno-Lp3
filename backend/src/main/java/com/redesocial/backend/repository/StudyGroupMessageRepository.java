package com.redesocial.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.redesocial.backend.model.StudyGroupMessage;


@Repository
public interface StudyGroupMessageRepository extends JpaRepository<StudyGroupMessage, Long>{
    List<StudyGroupMessage> findByStudyGroupIdOrderByCreatedAtAsc(Long studyGroupId);

}
