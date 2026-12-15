package com.redesocial.backend.service;

import com.redesocial.backend.model.Follow;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.FollowRepository;
import com.redesocial.backend.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        if (myId.equals(targetId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Você não pode seguir a si mesmo");
        }

        Student me = studentRepo.findById(myId).orElseThrow();
        Student target = studentRepo.findById(targetId)
                .filter(s -> s.getDeletedAt() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Aluno não encontrado"));

        // se já segue, não faz nada (evita contar duas vezes)
        if (followRepo.existsByFollowerIdAndFollowedId(myId, targetId)) {
            return;
        }

        followRepo.save(new Follow(myId, targetId));
        me.setFollowingCount(me.getFollowingCount() + 1);
        target.setFollowersCount(target.getFollowersCount() + 1);
        // não precisa chamar save(): dentro do @Transactional o JPA percebe a mudança sozinho
    }

    @Transactional
    public void unfollow(Long myId, Long targetId) {
        long deleted = followRepo.deleteByFollowerIdAndFollowedId(myId, targetId);
        if (deleted == 0) {
            return; // não seguia, nada a fazer
        }

        Student me = studentRepo.findById(myId).orElseThrow();
        Student target = studentRepo.findById(targetId).orElseThrow();
        me.setFollowingCount(Math.max(0, me.getFollowingCount() - 1));
        target.setFollowersCount(Math.max(0, target.getFollowersCount() - 1));
    }
}