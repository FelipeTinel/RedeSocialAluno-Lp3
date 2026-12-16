package com.redesocial.backend.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.student.StudentProfileResponseDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.student.StudentUpdateRequestDTO;
import com.redesocial.backend.exception.ConflictException;
import com.redesocial.backend.exception.ForbiddenActionException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class StudentService{

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }
    
    @Transactional(readOnly=true)
    public Page<StudentSummaryDTO> listActive(String searchTerm, Pageable pageable){

    Page<Student> students;
        // filtra alunos ativos por busca
        if (searchTerm != null && !searchTerm.isBlank()){
            students = studentRepository.searchActive(searchTerm.trim(), pageable);
        } else{
            students = studentRepository.findByDeletedAtIsNullOrderByNameAsc(pageable);
        }

        return students.map(student -> toSummary(student));
    }

    @Transactional
    public StudentProfileResponseDTO update(Long id, Long currentStudentId, StudentUpdateRequestDTO dto){
        // valida se é o próprio aluno
        if (!id.equals(currentStudentId)) throw new ForbiddenActionException("Você só pode editar o próprio perfil");
        
        Student student = findStudentOrThrow(id);

        String trimmedEmail = dto.email().trim();
        String trimmedRegistration = dto.registration().trim();

        // impede email duplicado
        if (studentRepository.existsByEmailAndIdNot(trimmedEmail, id)){
            throw new ConflictException("Esse email já existe");
        }
        // impede matrícula duplicada
        if (studentRepository.existsByRegistrationAndIdNot(trimmedRegistration, id)){
            throw new ConflictException("Essa matricula já existe");
        }
        
        student.setName(dto.name().trim());
        student.setRegistration(trimmedRegistration);
        student.setEmail(trimmedEmail);
        student.setCourse(dto.course().trim());
        student.setSemester(dto.semester());
        student.setBio(normalizeOptionalText(dto.bio()));
        student.setAvatarUrl(normalizeOptionalText(dto.avatarUrl()));
        String normalizedBannerColor = normalizeOptionalText(dto.bannerColor());
        // mantém cor atual se vazia
        if (normalizedBannerColor != null) {
            student.setBannerColor(normalizedBannerColor);
        }
        
        Student updated = studentRepository.save(student);
        return toProfile(updated);
    }

    @Transactional
    public void delete(Long id, Long currentStudentId){
        // valida se é o próprio aluno
        if (!id.equals(currentStudentId)) throw new ForbiddenActionException("Você não pode deletar o perfil de outra pessoa");

        Student student = findStudentOrThrow(id);
        // realiza exclusão lógica do aluno
        student.setDeletedAt(LocalDateTime.now());
        studentRepository.save(student);
    }


    private Student findStudentOrThrow(Long id){
        return studentRepository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(() -> new StudentNotFoundException("Estudante não encontrado"));
    }

    private String normalizeOptionalText(String value){
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    private StudentSummaryDTO toSummary(Student student){
        return new StudentSummaryDTO(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getCourse(),
            student.getSemester(),
            student.getAvatarUrl(),
            student.getBannerColor()
        );
    }

    private StudentProfileResponseDTO toProfile(Student student){
        return new StudentProfileResponseDTO(
            student.getId(),
            student.getRegistration(),
            student.getName(),
            student.getEmail(),
            student.getCourse(),
            student.getSemester(),
            student.getAvatarUrl(),
            student.getBio(),
            student.getBannerColor(),
            student.getFollowersCount(),
            student.getFollowingCount(),
            false,
            true
        );
    }
}