package com.example.studentmanagement.marks.controller;

import com.example.studentmanagement.marks.dto.MarkRequest;
import com.example.studentmanagement.marks.dto.MarkResponse;
import com.example.studentmanagement.marks.dto.ResultSummary;
import com.example.studentmanagement.marks.service.MarksService;
import com.example.studentmanagement.security.JwtTokenService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/marks")
public class MarksController {
    private final MarksService marks;

    public MarksController(MarksService marks) {
        this.marks = marks;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<MarkResponse> add(@Valid @RequestBody MarkRequest request) {
        MarkResponse created = marks.add(request);
        return ResponseEntity.created(URI.create("/api/marks/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public MarkResponse update(@PathVariable Long id, @Valid @RequestBody MarkRequest request) {
        return marks.update(id, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public List<MarkResponse> list(
            @RequestParam Long studentId, @RequestParam Long courseId, Authentication authentication) {
        requireOwnStudent(studentId, authentication);
        return marks.list(studentId, courseId);
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResultSummary summary(
            @RequestParam Long studentId, @RequestParam Long courseId, Authentication authentication) {
        requireOwnStudent(studentId, authentication);
        return marks.summary(studentId, courseId);
    }

    private void requireOwnStudent(Long studentId, Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STUDENT"))) {
            Object details = authentication.getDetails();
            if (!(details instanceof JwtTokenService.TokenClaims claims)
                    || !studentId.equals(claims.studentId())) {
                throw new AccessDeniedException("Students can only view their own marks.");
            }
        }
    }
}
