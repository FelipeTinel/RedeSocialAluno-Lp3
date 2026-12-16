package com.redesocial.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.post.PostResponseDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.exception.ForbiddenActionException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.CommentRepository;
import com.redesocial.backend.repository.PostLikeRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final StudentRepository studentRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    public PostService(
        PostRepository postRepository,
        StudentRepository studentRepository,
        CommentRepository commentRepository,
        PostLikeRepository postLikeRepository
    ) {
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
    }

    @Transactional
    public PostResponseDTO create(Long authorId, PostRequestDTO dto) {
        // valida autor ativo
        Student author = studentRepository.findById(authorId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(StudentNotFoundException::new);

        Post post = new Post();
        post.setContent(dto.content().trim());
        post.setImageUrl(normalizeImageUrl(dto.imageUrl()));
        post.setAuthor(author);

        Post saved = postRepository.save(post);
        return toResponse(saved, authorId);
    }

    @Transactional(readOnly = true)
    public Page<PostResponseDTO> findAll(Long currentStudentId, Pageable pageable) {
        // personaliza feed para aluno autenticado
        Page<Post> posts = (currentStudentId != null)
            ? postRepository.findFeedForStudent(currentStudentId, pageable)
            : postRepository.findByHiddenFalseOrderByCreatedAtDesc(pageable);
        return posts.map(post -> toResponse(post, currentStudentId));
    }

    @Transactional(readOnly = true)
    public Page<PostResponseDTO> findByAuthor(Long authorId, Long currentStudentId, Pageable pageable) {
        // lista apenas postagens visíveis
        return postRepository.findByAuthorIdAndHiddenFalseOrderByCreatedAtDesc(authorId, pageable)
            .map(post -> toResponse(post, currentStudentId));
    }

    @Transactional(readOnly = true)
    public PostResponseDTO findById(Long id, Long currentStudentId) {
        Post post = findPostOrThrow(id);
        return toResponse(post, currentStudentId);
    }

    @Transactional
    public PostResponseDTO update(Long postId, Long currentStudentId, PostRequestDTO dto) {
        Post post = findPostOrThrow(postId);

        // valida se é o autor
        if (!post.getAuthor().getId().equals(currentStudentId)) {
            throw new ForbiddenActionException("Apenas o autor pode editar esta postagem");
        }

        // atualiza apenas campos editáveis
        post.setContent(dto.content().trim());
        post.setImageUrl(normalizeImageUrl(dto.imageUrl()));

        Post updated = postRepository.save(post);
        return toResponse(updated, currentStudentId);
    }

    @Transactional
    public void delete(Long postId, Long currentStudentId) {
        Post post = findPostOrThrow(postId);

        // valida se é o autor
        if (!post.getAuthor().getId().equals(currentStudentId)) {
            throw new ForbiddenActionException("Apenas o autor pode excluir esta postagem");
        }

        // exclui postagem em cascata
        postRepository.delete(post);
    }

    private Post findPostOrThrow(Long id) {
        return postRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Postagem não encontrada"));
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        return imageUrl.trim();
    }

    private PostResponseDTO toResponse(Post post, Long currentStudentId) {
        Student author = post.getAuthor();
        StudentSummaryDTO authorSummary = new StudentSummaryDTO(
            author.getId(),
            author.getName(),
            author.getEmail(),
            author.getCourse(),
            author.getSemester(),
            author.getAvatarUrl(),
            author.getBannerColor()
        );

        long likesCount = postLikeRepository.countByPostId(post.getId());
        long commentsCount = commentRepository.countByPostId(post.getId());
        boolean likedByMe = currentStudentId != null
            && postLikeRepository.existsByPostIdAndStudentId(post.getId(), currentStudentId);

        return new PostResponseDTO(
            post.getId(),
            post.getContent(),
            post.getImageUrl(),
            authorSummary,
            likesCount,
            commentsCount,
            likedByMe,
            post.getCreatedAt(),
            post.getUpdatedAt()
        );
    }
}
