package com.redesocial.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.post.PostResponseDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final StudentRepository studentRepository;

    public PostService(PostRepository postRepository, StudentRepository studentRepository) {
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public PostResponseDTO create(Long authorId, PostRequestDTO dto) {
        Student author = studentRepository.findById(authorId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aluno não encontrado"));

        Post post = new Post();
        post.setContent(dto.content().trim());
        post.setImageUrl(normalizeImageUrl(dto.imageUrl()));
        post.setAuthor(author);

        Post saved = postRepository.save(post);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<PostResponseDTO> findAll(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<PostResponseDTO> findByAuthor(Long authorId, Pageable pageable) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId, pageable)
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PostResponseDTO findById(Long id) {
        Post post = findPostOrThrow(id);
        return toResponse(post);
    }

    @Transactional
    public PostResponseDTO update(Long postId, Long currentStudentId, PostRequestDTO dto) {
        Post post = findPostOrThrow(postId);

        if (!post.getAuthor().getId().equals(currentStudentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas o autor pode editar esta postagem");
        }

        post.setContent(dto.content().trim());
        post.setImageUrl(normalizeImageUrl(dto.imageUrl()));

        Post updated = postRepository.save(post);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long postId, Long currentStudentId) {
        Post post = findPostOrThrow(postId);

        if (!post.getAuthor().getId().equals(currentStudentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas o autor pode excluir esta postagem");
        }

        postRepository.delete(post);
    }

    private Post findPostOrThrow(Long id) {
        return postRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Postagem não encontrada"));
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        return imageUrl.trim();
    }

    private PostResponseDTO toResponse(Post post) {
        Student author = post.getAuthor();
        StudentSummaryDTO authorSummary = new StudentSummaryDTO(
            author.getId(),
            author.getRegistration(),
            author.getName(),
            author.getEmail(),
            author.getCourse(),
            author.getSemester(),
            author.getAvatarUrl()
        );

        return new PostResponseDTO(
            post.getId(),
            post.getContent(),
            post.getImageUrl(),
            authorSummary,
            post.getCreatedAt(),
            post.getUpdatedAt()
        );
    }
}
