package com.redesocial.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redesocial.backend.dto.post.CommentRequestDTO;
import com.redesocial.backend.dto.post.CommentResponseDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.model.Comment;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.CommentRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final StudentRepository studentRepository;

    public CommentService(
        CommentRepository commentRepository,
        PostRepository postRepository,
        StudentRepository studentRepository
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDTO> listByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Postagem não encontrada");
        }

        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public CommentResponseDTO create(Long postId, Long authorId, CommentRequestDTO dto) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Postagem não encontrada"));

        Student author = studentRepository.findById(authorId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aluno não encontrado"));

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(dto.content().trim());

        Comment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long postId, Long commentId, Long currentStudentId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentário não encontrado"));

        if (!comment.getPost().getId().equals(postId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentário não pertence a esta postagem");
        }

        // RN01: somente o autor pode excluir o próprio comentário
        if (!comment.getAuthor().getId().equals(currentStudentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas o autor pode excluir este comentário");
        }

        commentRepository.delete(comment);
    }

    private CommentResponseDTO toResponse(Comment comment) {
        Student author = comment.getAuthor();
        StudentSummaryDTO authorSummary = new StudentSummaryDTO(
            author.getId(),
            author.getRegistration(),
            author.getName(),
            author.getEmail(),
            author.getCourse(),
            author.getSemester(),
            author.getAvatarUrl()
        );

        return new CommentResponseDTO(
            comment.getId(),
            comment.getPost().getId(),
            comment.getContent(),
            authorSummary,
            comment.getCreatedAt()
        );
    }
}
