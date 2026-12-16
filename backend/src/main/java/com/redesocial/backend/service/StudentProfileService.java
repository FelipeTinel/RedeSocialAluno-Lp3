package com.redesocial.backend.service;

import com.redesocial.backend.dto.student.StudentProfileResponseDTO;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.FollowRepository;
import com.redesocial.backend.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentProfileService {

    private final StudentRepository studentRepo;
    private final FollowRepository followRepo;

    public StudentProfileService(StudentRepository studentRepo, FollowRepository followRepo) {
        this.studentRepo = studentRepo;
        this.followRepo = followRepo;
    }

    @Transactional(readOnly = true)
    public StudentProfileResponseDTO getProfile(Long studentId, Long viewerId) {
        // valida aluno ativo
        Student s = studentRepo.findById(studentId)
            .filter(x -> x.getDeletedAt() == null)
            .orElseThrow(() -> new StudentNotFoundException("Aluno não encontrado"));

        boolean own = viewerId != null && s.getId().equals(viewerId);
        // verifica se já segue
        boolean following = viewerId != null && !own
            && followRepo.existsByFollowerIdAndFollowedId(viewerId, studentId);

        return new StudentProfileResponseDTO(
            s.getId(),
            s.getRegistration(),
            s.getName(),
            own ? s.getEmail() : null, // oculta email de terceiros
            s.getCourse(),
            s.getSemester(),
            s.getAvatarUrl(),
            s.getBio(),
            s.getBannerColor(),
            s.getFollowersCount(),
            s.getFollowingCount(),
            following,
            own
        );
    }
}