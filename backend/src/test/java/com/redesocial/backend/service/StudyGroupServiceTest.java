package com.redesocial.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.redesocial.backend.exception.ConflictException;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.model.StudyGroup;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.repository.StudyGroupRepository;

class StudyGroupServiceTest {

    @Test
    void shouldRejectJoiningWhenGroupAlreadyHasTenMembers() {
        StudyGroupRepository studyGroupRepository = mock(StudyGroupRepository.class);
        StudentRepository studentRepository = mock(StudentRepository.class);
        StudyGroupService service = new StudyGroupService(studyGroupRepository, studentRepository);
        StudyGroup group = new StudyGroup();
        for (long id = 1; id <= 10; id++) {
            group.getMembers().add(student(id));
        }

        when(studyGroupRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(group));
        when(studentRepository.findById(11L)).thenReturn(Optional.of(student(11L)));
        when(studyGroupRepository.existsByIdAndMembersId(1L, 11L)).thenReturn(false);

        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> service.joinGroup(1L, 11L)
        );

        assertEquals("Este grupo já atingiu o limite de 10 participantes", exception.getMessage());
        assertEquals(10, group.getMembers().size());
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }
}
