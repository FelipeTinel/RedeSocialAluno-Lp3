package com.redesocial.backend.exception;

public class StudentNotFoundException extends ResourceNotFoundException {
    public StudentNotFoundException(String message) {
        super(message);
    }

    public StudentNotFoundException() {
        super("Aluno não encontrado");
    }
}
