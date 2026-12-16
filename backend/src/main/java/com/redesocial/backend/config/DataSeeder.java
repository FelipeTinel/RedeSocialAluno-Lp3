package com.redesocial.backend.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.redesocial.backend.model.Comment;
import com.redesocial.backend.model.Follow;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.PostLike;
import com.redesocial.backend.model.PostReport;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.model.StudyGroup;
import com.redesocial.backend.repository.CommentRepository;
import com.redesocial.backend.repository.FollowRepository;
import com.redesocial.backend.repository.PostLikeRepository;
import com.redesocial.backend.repository.PostReportRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;
import com.redesocial.backend.repository.StudyGroupRepository;

@Configuration
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final FollowRepository followRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final PostReportRepository postReportRepository;
    private final StudyGroupRepository studyGroupRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataSeeder(
        StudentRepository studentRepository,
        FollowRepository followRepository,
        PostRepository postRepository,
        CommentRepository commentRepository,
        PostLikeRepository postLikeRepository,
        PostReportRepository postReportRepository,
        StudyGroupRepository studyGroupRepository
    ) {
        this.studentRepository = studentRepository;
        this.followRepository = followRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
        this.postReportRepository = postReportRepository;
        this.studyGroupRepository = studyGroupRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            return;
        }

        String defaultHash = passwordEncoder.encode("123456");

        Student ana = createStudent("202610001", "Ana Souza", "ana.souza@uneb.br", "Sistemas de Informação", 4,
            "Apaixonada por desenvolvimento web e café.", defaultHash);
        Student bruno = createStudent("202610002", "Bruno Lima", "bruno.lima@uneb.br", "Sistemas de Informação", 5,
            "Estudando Spring Boot e arquitetura MVC.", defaultHash);
        Student carla = createStudent("202610003", "Carla Mendes", "carla.mendes@uneb.br", "Ciência da Computação", 3,
            "Monitora de Estrutura de Dados.", defaultHash);
        Student diego = createStudent("202610004", "Diego Santos", "diego.santos@uneb.br", "Sistemas de Informação", 6,
            "Focado em banco de dados e APIs REST.", defaultHash);
        Student elena = createStudent("202610005", "Elena Costa", "elena.costa@uneb.br", "Engenharia de Software", 2,
            "Iniciando no Angular e TypeScript!", defaultHash);
        Student vagner = createStudent("202610000", "Vagner Fonseca", "vagner.fonseca@uneb.br", "Sistemas de Informação", 67,
            "Professor de Linguagens de Programação III no curso de S.I da UNEB", defaultHash);

        studentRepository.saveAll(List.of(ana, bruno, carla, diego, elena, vagner));

        StudyGroup groupLp3 = createStudyGroup(
            "Spring Boot e MVC na Prática",
            "Linguagem de Programação III",
            "Grupo para revisar arquitetura MVC, JPA, DTOs e integração com Angular.",
            null,
            bruno,
            List.of(bruno, ana, diego)
        );
        StudyGroup groupEd = createStudyGroup(
            "Monitoria de Estrutura de Dados",
            "Estrutura de Dados",
            "Resolução de listas de árvores, grafos e algoritmos de ordenação.",
            null,
            carla,
            List.of(carla, elena, ana)
        );
        StudyGroup groupBd = createStudyGroup(
            "SQL e Modelagem Relacional",
            "Banco de Dados",
            "Normalização, consultas SQL e otimização de índices.",
            null,
            diego,
            List.of(diego, bruno, carla)
        );
        StudyGroup groupFrontend = createStudyGroup(
            "Angular e TypeScript do Zero",
            "Desenvolvimento Web",
            "Componentes, Reactive Forms, Angular Material e consumo de APIs REST.",
            null,
            elena,
            List.of(elena, ana)
        );
        StudyGroup groupEs = createStudyGroup(
            "Boas Práticas e Requisitos",
            "Engenharia de Software",
            "Discussão sobre requisitos funcionais, testes e versionamento com Git.",
            null,
            ana,
            List.of(ana, bruno, carla, diego, elena, vagner)
        );

        studyGroupRepository.saveAll(List.of(groupLp3, groupEd, groupBd, groupFrontend, groupEs));

        Post post1 = createPost(ana, "Alguém tem o resumo da aula de LP3 sobre arquitetura MVC com Spring Boot?", null, groupLp3);
        Post post2 = createPost(bruno, "Subi o projeto base no GitHub! Vamos revisar os endpoints RESTful hoje à noite.", null, null);
        Post post3 = createPost(carla, "Grupo de estudos de Estrutura de Dados nesta quinta-feira às 19h no laboratório 2.", null, groupEd);
        Post post4 = createPost(diego, "Dica rápida: sempre usem DTOs nos controllers para não expor as entidades JPA!", null, null);
        Post post5 = createPost(elena, "Primeiro componente em Angular funcionando sem erro de CORS! 🎉", null, groupFrontend);
        Post postVagner = createPost(
            vagner,
            "Eu quando me pedem para retirar as faltas na matéria de LP III",
            "/images/vagner-faltas.jpg",
            groupEs
        );

        postRepository.saveAll(List.of(post1, post2, post3, post4, post5, postVagner));

        commentRepository.saveAll(List.of(
            createComment(post1, bruno, "Tenho sim, Ana! Vou subir no grupo de estudos ainda hoje."),
            createComment(post1, diego, "Dá uma olhada também no PDF da AV4, tem o checklist certinho."),
            createComment(post2, ana, "Perfeito! Às 20h consigo revisar os controllers."),
            createComment(post3, elena, "Estarei lá! Preciso revisar árvores binárias."),
            createComment(post5, carla, "Boa, Elena! O começo em Angular é o mais chatinho mesmo.")
        ));

        postLikeRepository.saveAll(List.of(
            createLike(post1, bruno),
            createLike(post1, diego),
            createLike(post2, ana),
            createLike(post3, elena),
            createLike(post5, carla)
        ));

        List<Follow> follows = List.of(
            createFollow(ana, bruno),
            createFollow(ana, carla),
            createFollow(ana, diego),
            createFollow(bruno, ana),
            createFollow(bruno, diego),
            createFollow(carla, ana),
            createFollow(carla, elena),
            createFollow(diego, bruno),
            createFollow(elena, ana),
            createFollow(elena, carla),
            createFollow(ana, vagner),
            createFollow(bruno, vagner)
        );
        followRepository.saveAll(follows);
        studentRepository.saveAll(List.of(ana, bruno, carla, diego, elena, vagner));

        // 2 denúncias iniciais no post4 (de Diego): basta 1 denúncia ao vivo (ex.: por Ana) para atingir 3 e ocultar
        postReportRepository.saveAll(List.of(
            createReport(post4, bruno, "Conteúdo repetido no feed da turma."),
            createReport(post4, carla, "Fora do assunto principal da disciplina.")
        ));
    }

    private Student createStudent(
        String registration,
        String name,
        String email,
        String course,
        int semester,
        String bio,
        String passwordHash
    ) {
        Student student = new Student();
        student.setRegistration(registration);
        student.setName(name);
        student.setEmail(email);
        student.setCourse(course);
        student.setSemester(semester);
        student.setBio(bio);
        student.setPasswordHash(passwordHash);
        return student;
    }

    private StudyGroup createStudyGroup(
        String name,
        String subject,
        String description,
        String imageUrl,
        Student creator,
        List<Student> members
    ) {
        StudyGroup group = new StudyGroup();
        group.setName(name);
        group.setSubject(subject);
        group.setDescription(description);
        group.setImageUrl(imageUrl);
        group.setCreator(creator);
        group.getMembers().addAll(members);
        return group;
    }

    private Post createPost(Student author, String content, String imageUrl, StudyGroup studyGroup) {
        Post post = new Post();
        post.setAuthor(author);
        post.setContent(content);
        post.setImageUrl(imageUrl);
        post.setStudyGroup(studyGroup);
        return post;
    }

    private Comment createComment(Post post, Student author, String content) {
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(content);
        return comment;
    }

    private PostLike createLike(Post post, Student student) {
        PostLike like = new PostLike();
        like.setPost(post);
        like.setStudent(student);
        return like;
    }

    private Follow createFollow(Student follower, Student followed) {
        follower.setFollowingCount(follower.getFollowingCount() + 1);
        followed.setFollowersCount(followed.getFollowersCount() + 1);
        return new Follow(follower, followed);
    }

    private PostReport createReport(Post post, Student reporter, String reason) {
        PostReport report = new PostReport();
        report.setPost(post);
        report.setReporter(reporter);
        report.setReason(reason);
        return report;
    }
}
