package com.redesocial.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.post.PostRequestDTO;
import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupPostResponseDTO;
import com.redesocial.backend.exception.ForbiddenActionException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.model.StudyGroup;
import com.redesocial.backend.repository.CommentRepository;
import com.redesocial.backend.repository.PostLikeRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.repository.StudyGroupRepository;

@Service
public class StudyGroupPostService {

    private final StudyGroupRepository studyGroupRepository;
    private final PostRepository postRepository;
    private final StudentRepository studentRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    public StudyGroupPostService(
        StudyGroupRepository studyGroupRepository,
        PostRepository postRepository,
        StudentRepository studentRepository,
        CommentRepository commentRepository,
        PostLikeRepository postLikeRepository
    ) {
        this.studyGroupRepository = studyGroupRepository;
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
    }

    @Transactional(readOnly = true)
    public Page<StudyGroupPostResponseDTO> listByGroup(Long groupId, Long currentStudentId, Pageable pageable) {
        // valida existência do grupo
        findGroupOrThrow(groupId);
        return postRepository.findByStudyGroupIdAndHiddenFalseOrderByCreatedAtDesc(groupId, pageable)
            .map(post -> toResponse(post, currentStudentId));
    }

    @Transactional
    public StudyGroupPostResponseDTO createInGroup(Long groupId, Long studentId, PostRequestDTO dto) {
        StudyGroup group = findGroupOrThrow(groupId);
        // valida autor ativo
        Student author = studentRepository.findById(studentId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(StudentNotFoundException::new);

        // exige ser membro do grupo
        if (!studyGroupRepository.existsByIdAndMembersId(groupId, studentId)) {
            throw new ForbiddenActionException("Apenas membros podem publicar neste grupo de estudo");
        }

        Post post = new Post();
        post.setContent(dto.content().trim());
        post.setImageUrl(normalizeImageUrl(dto.imageUrl()));
        post.setAuthor(author);
        post.setStudyGroup(group);

        Post saved = postRepository.save(post);
        return toResponse(saved, studentId);
    }

    private StudyGroup findGroupOrThrow(Long groupId) {
        return studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Grupo de estudo não encontrado"));
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        return imageUrl.trim();
    }

    private StudyGroupPostResponseDTO toResponse(Post post, Long currentStudentId) {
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

        StudyGroup group = post.getStudyGroup();
        long likesCount = postLikeRepository.countByPostId(post.getId());
        long commentsCount = commentRepository.countByPostId(post.getId());
        boolean likedByMe = currentStudentId != null
            && postLikeRepository.existsByPostIdAndStudentId(post.getId(), currentStudentId);

        return new StudyGroupPostResponseDTO(
            post.getId(),
            group.getId(),
            group.getName(),
            post.getContent(),
            post.getImageUrl(),
            authorSummary,
            likesCount,
            commentsCount,
            likedByMe,
            post.getCreatedAt()
        );
    }
}
