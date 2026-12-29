package com.example.studentmanagement.auth.service;

import com.example.studentmanagement.auth.entity.AuthUser;
import com.example.studentmanagement.auth.repository.AuthUserRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AccountBootstrap implements ApplicationRunner {
    private final AuthUserRepository users;
    private final PasswordHasher passwords;
    private final List<BootstrapAccount> accounts;

    public AccountBootstrap(
            AuthUserRepository users,
            PasswordHasher passwords,
            @Value("${app.bootstrap.admin-email:}") String adminEmail,
            @Value("${app.bootstrap.admin-password:}") String adminPassword,
            @Value("${app.bootstrap.faculty-email:}") String facultyEmail,
            @Value("${app.bootstrap.faculty-password:}") String facultyPassword,
            @Value("${app.bootstrap.student-email:}") String studentEmail,
            @Value("${app.bootstrap.student-password:}") String studentPassword,
            @Value("${app.bootstrap.student-id:1}") Long studentId) {
        this.users = users;
        this.passwords = passwords;
        this.accounts = List.of(
                new BootstrapAccount(adminEmail, adminPassword, "ADMIN", null),
                new BootstrapAccount(facultyEmail, facultyPassword, "FACULTY", null),
                new BootstrapAccount(studentEmail, studentPassword, "STUDENT", studentId));
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (BootstrapAccount account : accounts) {
            if (account.email().isBlank() && account.password().isBlank()) {
                continue;
            }
            if (account.email().isBlank() || account.password().isBlank()) {
                throw new IllegalStateException("Both email and password are required for each configured bootstrap account.");
            }
            String email = account.email().trim().toLowerCase();
            if (!users.existsByEmailIgnoreCase(email)) {
                users.save(new AuthUser(
                        email, passwords.hash(account.password()), account.role(), account.studentId()));
            }
        }
    }

    private record BootstrapAccount(String email, String password, String role, Long studentId) {}
}
