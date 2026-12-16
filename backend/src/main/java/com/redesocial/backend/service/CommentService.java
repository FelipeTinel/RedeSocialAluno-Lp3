package com.redesocial.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.post.CommentRequestDTO;
import com.redesocial.backend.dto.post.CommentResponseDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.exception.ForbiddenActionException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Comment;
import com.redesocial.backend.model.NotificationType;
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
    private final NotificationService notificationService;

    public CommentService(
        CommentRepository commentRepository,
        PostRepository postRepository,
        StudentRepository studentRepository,
        NotificationService notificationService
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDTO> listByPost(Long postId) {
        // valida existência da postagem
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Postagem não encontrada");
        }

        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public CommentResponseDTO create(Long postId, Long authorId, CommentRequestDTO dto) {
        // valida postagem existente
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new ResourceNotFoundException("Postagem não encontrada"));

        // valida autor ativo
        Student author = studentRepository.findById(authorId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(StudentNotFoundException::new);

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(dto.content().trim());

        // envia notificação ao autor
        notificationService.createAndSend(
            post.getAuthor().getId(),
            authorId,
            postId,
            NotificationType.COMMENT
        );

        Comment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long postId, Long commentId, Long currentStudentId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new ResourceNotFoundException("Comentário não encontrado"));

        // valida vínculo com a postagem
        if (!comment.getPost().getId().equals(postId)) {
            throw new ResourceNotFoundException("Comentário não pertence a esta postagem");
        }

        // valida se é o autor
        if (!comment.getAuthor().getId().equals(currentStudentId)) {
            throw new ForbiddenActionException("Apenas o autor pode excluir este comentário");
        }

        commentRepository.delete(comment);
    }

    private CommentResponseDTO toResponse(Comment comment) {
        Student author = comment.getAuthor();
        StudentSummaryDTO authorSummary = new StudentSummaryDTO(
            author.getId(),
            author.getName(),
            author.getEmail(),
            author.getCourse(),
            author.getSemester(),
            author.getAvatarUrl(),
            author.getBannerColor()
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
