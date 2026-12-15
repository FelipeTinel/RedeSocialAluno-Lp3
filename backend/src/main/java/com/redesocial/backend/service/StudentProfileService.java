package com.redesocial.backend.service;

import com.redesocial.backend.dto.student.StudentProfileResponseDTO;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.FollowRepository;
import com.redesocial.backend.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        Student s = studentRepo.findById(studentId)
            .filter(x -> x.getDeletedAt() == null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aluno não encontrado"));

        boolean own = viewerId != null && s.getId().equals(viewerId);
        boolean following = viewerId != null && !own
            && followRepo.existsByFollowerIdAndFollowedId(viewerId, studentId);

        return new StudentProfileResponseDTO(
            s.getId(),
            s.getName(),
            own ? s.getEmail() : null, // e-mail só aparece no próprio perfil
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