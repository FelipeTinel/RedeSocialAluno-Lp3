package com.redesocial.backend.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.redesocial.backend.model.Post;
import com.redesocial.backend.model.Student;
import com.redesocial.backend.repository.PostRepository;
import com.redesocial.backend.repository.StudentRepository;

@Configuration
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final PostRepository postRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataSeeder(StudentRepository studentRepository, PostRepository postRepository) {
        this.studentRepository = studentRepository;
        this.postRepository = postRepository;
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

        List<Post> initialPosts = List.of(
            createPost(ana, "Alguém tem o resumo da aula de LP3 sobre arquitetura MVC com Spring Boot?", null),
            createPost(bruno, "Subi o projeto base no GitHub! Vamos revisar os endpoints RESTful hoje à noite.", null),
            createPost(carla, "Grupo de estudos de Estrutura de Dados nesta quinta-feira às 19h no laboratório 2.", null),
            createPost(diego, "Dica rápida: sempre usem DTOs nos controllers para não expor as entidades JPA!", null),
            createPost(elena, "Primeiro componente em Angular funcionando sem erro de CORS! 🎉", null)
        );

        postRepository.saveAll(initialPosts);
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
}
