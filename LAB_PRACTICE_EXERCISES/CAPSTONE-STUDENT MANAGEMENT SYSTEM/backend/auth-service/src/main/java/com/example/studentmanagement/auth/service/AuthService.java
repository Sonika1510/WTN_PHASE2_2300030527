package com.example.studentmanagement.auth.service;

import com.example.studentmanagement.auth.client.StudentProfileClient;
import com.example.studentmanagement.auth.dto.AuthResponse;
import com.example.studentmanagement.auth.dto.LoginRequest;
import com.example.studentmanagement.auth.dto.RegisterRequest;
import com.example.studentmanagement.auth.dto.StudentProfileRequest;
import com.example.studentmanagement.auth.entity.AuthUser;
import com.example.studentmanagement.auth.repository.AuthUserRepository;
import com.example.studentmanagement.security.JwtTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import feign.FeignException;

@Service
public class AuthService {
    private final AuthUserRepository users;
    private final PasswordHasher passwords;
    private final JwtTokenService tokens;
    private final StudentProfileClient students;
    private final long validitySeconds;

    public AuthService(
            AuthUserRepository users,
            PasswordHasher passwords,
            JwtTokenService tokens,
            StudentProfileClient students,
            @Value("${app.jwt.validity-seconds:1800}") long validitySeconds) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
        this.students = students;
        this.validitySeconds = validitySeconds;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account already exists for this email.");
        }
        StudentProfileRequest profileRequest = new StudentProfileRequest(
                request.firstName().trim(), request.lastName().trim(), email);
        final Long studentId;
        try {
            studentId = students.create(profileRequest).id();
        } catch (FeignException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Student profile service is unavailable.");
        }
        AuthUser user = users.save(new AuthUser(
                email, passwords.hash(request.password()), "STUDENT", studentId));
        return response(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AuthUser user = users.findByEmailIgnoreCase(request.email().trim())
                .filter(AuthUser::isEnabled)
                .filter(account -> passwords.matches(request.password(), account.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));
        return response(user);
    }

    private AuthResponse response(AuthUser user) {
        return new AuthResponse(
                tokens.issue(user.getEmail(), user.getRole(), user.getStudentId()),
                "Bearer",
                validitySeconds,
                user.getEmail(),
                user.getRole(),
                user.getStudentId());
    }
}
