package com.redesocial.backend.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.redesocial.backend.model.Student;

@Service
public class JwtService {

    private static final String ISSUER = "redesocial-backend";

    private final Algorithm algorithm;
    private final long expirationMs;

    public JwtService(
        @Value("${app.jwt.secret}") String secret,
        @Value("${app.jwt.expiration-ms}") long expirationMs
    ) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationMs = expirationMs;
    }

    public String generateToken(Student student) {
        Instant now = Instant.now();
        return JWT.create()
            .withIssuer(ISSUER)
            .withSubject(student.getId().toString())
            .withClaim("email", student.getEmail())
            .withIssuedAt(now)
            .withExpiresAt(now.plusMillis(expirationMs))
            .sign(algorithm);
    }

    public Long validateAndGetStudentId(String token) {
        DecodedJWT decoded = JWT.require(algorithm)
            .withIssuer(ISSUER)
            .build()
            .verify(token);
        return Long.valueOf(decoded.getSubject());
    }

    public Long extractStudentId(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token de autenticação ausente ou inválido"
            );
        }

        String token = authorizationHeader.substring(7);
        try {
            return validateAndGetStudentId(token);
        } catch (JWTVerificationException e) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token inválido ou expirado"
            );
        }
    }

    public Long extractStudentIdOptional(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }
        return extractStudentId(authorizationHeader);
    }
}
