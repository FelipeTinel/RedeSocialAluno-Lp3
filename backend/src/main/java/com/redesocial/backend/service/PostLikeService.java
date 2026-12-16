package com.redesocial.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.post.PostLikeResponseDTO;
import com.redesocial.backend.exception.ConflictException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.NotificationType;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.PostLike;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.PostLikeRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public PostLikeService(
        PostLikeRepository postLikeRepository,
        PostRepository postRepository,
        StudentRepository studentRepository,
        NotificationService notificationService
    ) {
        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PostLikeResponseDTO like(Long postId, Long studentId) {
        // valida postagem existente
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Postagem não encontrada"));

        // valida aluno ativo
        Student student = studentRepository.findById(studentId)
            .filter(s -> s.getDeletedAt() == null)
            .orElseThrow(StudentNotFoundException::new);

        // impede curtida duplicada
        if (postLikeRepository.existsByPostIdAndStudentId(postId, studentId)) {
            throw new ConflictException("Você já curtiu esta postagem");
        }

        PostLike like = new PostLike();
        like.setPost(post);
        like.setStudent(student);
        postLikeRepository.save(like);

        // envia notificação ao autor
        notificationService.createAndSend(
            post.getAuthor().getId(), 
            studentId, 
            postId,
            NotificationType.LIKE
        );

        long likesCount = postLikeRepository.countByPostId(postId);
        return new PostLikeResponseDTO(postId, likesCount, true);
    }

    @Transactional
    public PostLikeResponseDTO unlike(Long postId, Long studentId) {
        // valida existência da postagem
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Postagem não encontrada");
        }

        // exige curtida prévia
        PostLike like = postLikeRepository.findByPostIdAndStudentId(postId, studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Você ainda não curtiu esta postagem"));

        postLikeRepository.delete(like);

        long likesCount = postLikeRepository.countByPostId(postId);
        return new PostLikeResponseDTO(postId, likesCount, false);
    }
}
