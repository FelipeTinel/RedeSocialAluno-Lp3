package com.redesocial.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redesocial.backend.dto.post.PostLikeResponseDTO;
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

    public PostLikeService(
        PostLikeRepository postLikeRepository,
        PostRepository postRepository,
        StudentRepository studentRepository
    ) {
        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public PostLikeResponseDTO like(Long postId, Long studentId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Postagem não encontrada"));

        Student student = studentRepository.findById(studentId)
            .filter(s -> s.getDeletedAt() == null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aluno não encontrado"));

        if (postLikeRepository.existsByPostIdAndStudentId(postId, studentId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Você já curtiu esta postagem");
        }

        PostLike like = new PostLike();
        like.setPost(post);
        like.setStudent(student);
        postLikeRepository.save(like);

        long likesCount = postLikeRepository.countByPostId(postId);
        return new PostLikeResponseDTO(postId, likesCount, true);
    }

    @Transactional
    public PostLikeResponseDTO unlike(Long postId, Long studentId) {
        if (!postRepository.existsById(postId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Postagem não encontrada");
        }

        PostLike like = postLikeRepository.findByPostIdAndStudentId(postId, studentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Você ainda não curtiu esta postagem"));

        postLikeRepository.delete(like);

        long likesCount = postLikeRepository.countByPostId(postId);
        return new PostLikeResponseDTO(postId, likesCount, false);
    }
}
