package com.redesocial.backend.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.redesocial.backend.model.Comment;
import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.PostLike;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.CommentRepository;
import com.redesocial.backend.repository.PostLikeRepository;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Configuration
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataSeeder(
        StudentRepository studentRepository,
        PostRepository postRepository,
        CommentRepository commentRepository,
        PostLikeRepository postLikeRepository
    ) {
        this.studentRepository = studentRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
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

        studentRepository.saveAll(List.of(ana, bruno, carla, diego, elena));

        Post post1 = createPost(ana, "Alguém tem o resumo da aula de LP3 sobre arquitetura MVC com Spring Boot?", null);
        Post post2 = createPost(bruno, "Subi o projeto base no GitHub! Vamos revisar os endpoints RESTful hoje à noite.", null);
        Post post3 = createPost(carla, "Grupo de estudos de Estrutura de Dados nesta quinta-feira às 19h no laboratório 2.", null);
        Post post4 = createPost(diego, "Dica rápida: sempre usem DTOs nos controllers para não expor as entidades JPA!", null);
        Post post5 = createPost(elena, "Primeiro componente em Angular funcionando sem erro de CORS! 🎉", null);

        postRepository.saveAll(List.of(post1, post2, post3, post4, post5));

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

    private Post createPost(Student author, String content, String imageUrl) {
        Post post = new Post();
        post.setAuthor(author);
        post.setContent(content);
        post.setImageUrl(imageUrl);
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
}
