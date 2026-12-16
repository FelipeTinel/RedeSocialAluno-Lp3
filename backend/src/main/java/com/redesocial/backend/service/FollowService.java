package com.redesocial.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.exception.ConflictException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Follow;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.FollowRepository;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class FollowService {

    private final FollowRepository followRepo;
    private final StudentRepository studentRepo;

    public FollowService(FollowRepository followRepo, StudentRepository studentRepo) {
        this.followRepo = followRepo;
        this.studentRepo = studentRepo;
    }

    @Transactional
    public void follow(Long myId, Long targetId) {
        // impede seguir a si mesmo
        if (myId.equals(targetId)) {
            throw new ConflictException("Você não pode seguir a si mesmo");
        }

        // valida alunos ativos
        Student me = studentRepo.findByIdAndDeletedAtIsNull(myId)
            .orElseThrow(StudentNotFoundException::new);
        Student target = studentRepo.findByIdAndDeletedAtIsNull(targetId)
            .orElseThrow(StudentNotFoundException::new);

        // impede seguir duplicado
        if (followRepo.existsByFollowerIdAndFollowedId(myId, targetId)) {
            throw new ConflictException("Você já segue este aluno");
        }

        followRepo.save(new Follow(me, target));
        // incrementa contadores de seguidores
        me.setFollowingCount(me.getFollowingCount() + 1);
        target.setFollowersCount(target.getFollowersCount() + 1);
    }

    @Transactional
    public void unfollow(Long myId, Long targetId) {
        // valida alunos ativos
        Student me = studentRepo.findByIdAndDeletedAtIsNull(myId)
            .orElseThrow(StudentNotFoundException::new);
        Student target = studentRepo.findByIdAndDeletedAtIsNull(targetId)
            .orElseThrow(StudentNotFoundException::new);

        // exige vínculo de seguimento
        Follow follow = followRepo.findByFollowerIdAndFollowedId(myId, targetId)
            .orElseThrow(() -> new ResourceNotFoundException("Você não segue este aluno"));

        followRepo.delete(follow);
        // decrementa contadores sem negativar
        me.setFollowingCount(Math.max(0, me.getFollowingCount() - 1));
        target.setFollowersCount(Math.max(0, target.getFollowersCount() - 1));
    }
}
