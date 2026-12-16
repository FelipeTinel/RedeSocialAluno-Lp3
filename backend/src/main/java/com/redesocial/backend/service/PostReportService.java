package com.redesocial.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.post.PostReportRequestDTO;
import com.redesocial.backend.dto.post.PostReportResponseDTO;
import com.redesocial.backend.exception.ConflictException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.PostReport;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.PostReportRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Service
public class PostReportService {

    // limite de denúncias para ocultar
    private static final long HIDE_THRESHOLD = 3L;

    private final PostReportRepository postReportRepository;
    private final PostRepository postRepository;
    private final StudentRepository studentRepository;

    public PostReportService(
        PostReportRepository postReportRepository,
        PostRepository postRepository,
        StudentRepository studentRepository
    ) {
        this.postReportRepository = postReportRepository;
        this.postRepository = postRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public PostReportResponseDTO report(Long postId, Long reporterId, PostReportRequestDTO dto) {
        // valida postagem existente e visível
        Post post = postRepository.findById(postId)
            .filter(p -> !p.isHidden())
            .orElseThrow(() -> new ResourceNotFoundException("Postagem não encontrada"));

        // valida denunciante ativo
        Student reporter = studentRepository.findByIdAndDeletedAtIsNull(reporterId)
            .orElseThrow(StudentNotFoundException::new);

        // impede denunciar própria postagem
        if (post.getAuthor().getId().equals(reporterId)) {
            throw new ConflictException("Você não pode denunciar a própria postagem");
        }

        // impede denúncia duplicada
        if (postReportRepository.existsByPostIdAndReporterId(postId, reporterId)) {
            throw new ConflictException("Você já denunciou esta postagem");
        }

        PostReport report = new PostReport();
        report.setPost(post);
        report.setReporter(reporter);
        report.setReason(dto.reason().trim());
        postReportRepository.save(report);

        long reportsCount = postReportRepository.countByPostId(postId);
        // oculta post ao atingir limite
        if (reportsCount >= HIDE_THRESHOLD) {
            post.setHidden(true);
            postRepository.save(post);
        }

        return new PostReportResponseDTO(postId, reportsCount, post.isHidden());
    }
}
