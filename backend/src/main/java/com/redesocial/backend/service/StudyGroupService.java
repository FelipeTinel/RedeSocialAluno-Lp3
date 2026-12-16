package com.redesocial.backend.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redesocial.backend.dto.student.StudentSummaryDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupMembershipResponseDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupRequestDTO;
import com.redesocial.backend.dto.studygroup.StudyGroupResponseDTO;
import com.redesocial.backend.exception.ConflictException;
import com.redesocial.backend.exception.ForbiddenActionException;
import com.redesocial.backend.exception.ResourceNotFoundException;
import com.redesocial.backend.exception.StudentNotFoundException;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.model.StudyGroup;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.repository.StudyGroupRepository;

@Service
public class StudyGroupService {
    private static final int MAX_MEMBERS = 10;

    private final StudyGroupRepository studyGroupRepository;
    private final StudentRepository studentRepository;

    public StudyGroupService(
        StudyGroupRepository studyGroupRepository,
        StudentRepository studentRepository
    ) {
        this.studyGroupRepository = studyGroupRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public StudyGroupResponseDTO create(Long creatorId, StudyGroupRequestDTO dto) {
        Student creator = findActiveStudentOrThrow(creatorId);

        StudyGroup studyGroup = new StudyGroup();
        studyGroup.setName(dto.name().trim());
        studyGroup.setSubject(dto.subject().trim());
        studyGroup.setDescription(normalizeOptionalText(dto.description()));
        studyGroup.setImageUrl(normalizeOptionalText(dto.imageUrl()));
        studyGroup.setCreator(creator);
        // adiciona criador como membro
        studyGroup.getMembers().add(creator);

        StudyGroup saved = studyGroupRepository.save(studyGroup);
        return toResponse(saved, creatorId);
    }

    @Transactional(readOnly = true)
    public Page<StudyGroupResponseDTO> findAll(Long currentStudentId, String subject, Pageable pageable) {
        Page<StudyGroup> groups;
        // filtra grupos por disciplina
        if (subject != null && !subject.isBlank()) {
            groups = studyGroupRepository.findBySubjectContainingIgnoreCaseOrderByCreatedAtDesc(
                subject.trim(),
                pageable
            );
        } else {
            groups = studyGroupRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        return groups.map(group -> toResponse(group, currentStudentId));
    }

    @Transactional(readOnly = true)
    public Page<StudyGroupResponseDTO> findByMember(Long studentId, Long currentStudentId, Pageable pageable) {
        return studyGroupRepository.findByMembersIdOrderByCreatedAtDesc(studentId, pageable)
            .map(group -> toResponse(group, currentStudentId));
    }

    @Transactional(readOnly = true)
    public StudyGroupResponseDTO findById(Long id, Long currentStudentId) {
        StudyGroup group = findGroupOrThrow(id);
        return toResponse(group, currentStudentId);
    }

    @Transactional
    public StudyGroupResponseDTO update(Long groupId, Long currentStudentId, StudyGroupRequestDTO dto) {
        StudyGroup group = findGroupOrThrow(groupId);

        // valida se é o criador
        if (!group.getCreator().getId().equals(currentStudentId)) {
            throw new ForbiddenActionException("Apenas o criador pode editar este grupo de estudo");
        }

        group.setName(dto.name().trim());
        group.setSubject(dto.subject().trim());
        group.setDescription(normalizeOptionalText(dto.description()));
        group.setImageUrl(normalizeOptionalText(dto.imageUrl()));

        StudyGroup updated = studyGroupRepository.save(group);
        return toResponse(updated, currentStudentId);
    }

    @Transactional
    public void delete(Long groupId, Long currentStudentId) {
        StudyGroup group = findGroupOrThrow(groupId);

        // valida se é o criador
        if (!group.getCreator().getId().equals(currentStudentId)) {
            throw new ForbiddenActionException("Apenas o criador pode excluir este grupo de estudo");
        }

        studyGroupRepository.delete(group);
    }

    @Transactional
    public StudyGroupResponseDTO joinGroup(Long groupId, Long currentStudentId) {
        StudyGroup group = studyGroupRepository.findByIdForUpdate(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Grupo de estudo não encontrado"));
        Student student = findActiveStudentOrThrow(currentStudentId);

        // impede entrada duplicada no grupo
        if (studyGroupRepository.existsByIdAndMembersId(groupId, currentStudentId)) {
            throw new ConflictException("Você já participa deste grupo de estudo");
        }

        if (group.getMembers().size() >= MAX_MEMBERS) {
            throw new ConflictException("Este grupo já atingiu o limite de 10 participantes");
        }

        // adiciona aluno aos membros
        group.getMembers().add(student);
        StudyGroup updated = studyGroupRepository.save(group);
        return toResponse(updated, currentStudentId);
    }

    @Transactional
    public StudyGroupResponseDTO leaveGroup(Long groupId, Long currentStudentId) {
        StudyGroup group = findGroupOrThrow(groupId);
        findActiveStudentOrThrow(currentStudentId);

        // exige participação prévia no grupo
        if (!studyGroupRepository.existsByIdAndMembersId(groupId, currentStudentId)) {
            throw new ConflictException("Você não participa deste grupo de estudo");
        }

        // impede saída do criador
        if (group.getCreator().getId().equals(currentStudentId)) {
            throw new ConflictException("O criador não pode sair do próprio grupo; exclua o grupo se desejar");
        }

        // remove aluno dos membros
        group.getMembers().removeIf(member -> member.getId().equals(currentStudentId));
        StudyGroup updated = studyGroupRepository.save(group);
        return toResponse(updated, currentStudentId);
    }

    @Transactional(readOnly = true)
    public List<StudentSummaryDTO> listMembers(Long groupId) {
        StudyGroup group = findGroupOrThrow(groupId);
        // filtra membros ativos em ordem
        return group.getMembers().stream()
            .filter(member -> member.getDeletedAt() == null)
            .sorted(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER))
            .map(this::toStudentSummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public StudyGroupMembershipResponseDTO getMembership(Long groupId, Long currentStudentId) {
        StudyGroup group = findGroupOrThrow(groupId);
        long membersCount = group.getMembers().size();
        boolean joinedByMe = currentStudentId != null
            && studyGroupRepository.existsByIdAndMembersId(groupId, currentStudentId);
        return new StudyGroupMembershipResponseDTO(group.getId(), membersCount, joinedByMe);
    }

    private StudyGroup findGroupOrThrow(Long groupId) {
        return studyGroupRepository.findById(groupId)
            .orElseThrow(() -> new ResourceNotFoundException("Grupo de estudo não encontrado"));
    }

    private Student findActiveStudentOrThrow(Long studentId) {
        return studentRepository.findById(studentId)
            .filter(student -> student.getDeletedAt() == null)
            .orElseThrow(StudentNotFoundException::new);
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private StudentSummaryDTO toStudentSummary(Student student) {
        return new StudentSummaryDTO(
            student.getId(),
            student.getName(),
            student.getEmail(),
            student.getCourse(),
            student.getSemester(),
            student.getAvatarUrl(),
            student.getBannerColor()
        );
    }

    private StudyGroupResponseDTO toResponse(StudyGroup group, Long currentStudentId) {
        StudentSummaryDTO creatorSummary = toStudentSummary(group.getCreator());

        long membersCount = group.getMembers().size();
        boolean joinedByMe = currentStudentId != null
            && group.getMembers().stream().anyMatch(member -> member.getId().equals(currentStudentId));

        return new StudyGroupResponseDTO(
            group.getId(),
            group.getName(),
            group.getSubject(),
            group.getDescription(),
            group.getImageUrl(),
            creatorSummary,
            membersCount,
            joinedByMe,
            group.getCreatedAt(),
            group.getUpdatedAt()
        );
    }
}
