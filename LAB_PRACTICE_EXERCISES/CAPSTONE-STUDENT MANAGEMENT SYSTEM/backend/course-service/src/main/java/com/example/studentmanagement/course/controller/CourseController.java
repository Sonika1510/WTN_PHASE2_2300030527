package com.example.studentmanagement.course.controller;

import com.example.studentmanagement.course.dto.CourseRequest;
import com.example.studentmanagement.course.dto.CourseResponse;
import com.example.studentmanagement.course.dto.EnrollmentRequest;
import com.example.studentmanagement.course.dto.EnrollmentResponse;
import com.example.studentmanagement.course.service.CourseService;
import com.example.studentmanagement.security.JwtTokenService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courses;

    public CourseController(CourseService courses) {
        this.courses = courses;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest request) {
        CourseResponse created = courses.create(request);
        return ResponseEntity.created(URI.create("/api/courses/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public CourseResponse get(@PathVariable Long id) {
        return courses.get(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public List<CourseResponse> list() {
        return courses.list();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return courses.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courses.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{courseId}/enrollments")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public EnrollmentResponse enroll(
            @PathVariable Long courseId,
            @Valid @RequestBody EnrollmentRequest request,
            Authentication authentication) {
        requireOwnStudent(request.studentId(), authentication);
        return courses.enroll(courseId, request.studentId());
    }

    @GetMapping("/{courseId}/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public List<Long> enrolledStudentIds(@PathVariable Long courseId) {
        return courses.enrolledStudentIds(courseId);
    }

    @GetMapping("/{courseId}/enrollments")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public List<Long> enrollments(@PathVariable Long courseId) {
        return courses.enrolledStudentIds(courseId);
    }

    @GetMapping("/{courseId}/students/{studentId}/enrollment")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public EnrollmentResponse enrollment(
            @PathVariable Long courseId, @PathVariable Long studentId, Authentication authentication) {
        requireOwnStudent(studentId, authentication);
        return courses.enrollment(courseId, studentId);
    }

    private void requireOwnStudent(Long studentId, Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STUDENT"))) {
            Object details = authentication.getDetails();
            if (!(details instanceof JwtTokenService.TokenClaims claims)
                    || !studentId.equals(claims.studentId())) {
                throw new AccessDeniedException("Students can only access their own enrollments.");
            }
        }
    }
}
