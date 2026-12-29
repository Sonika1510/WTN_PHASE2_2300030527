package com.example.studentmanagement.course.service;

import com.example.studentmanagement.course.client.StudentClient;
import com.example.studentmanagement.course.dto.CourseRequest;
import com.example.studentmanagement.course.dto.CourseResponse;
import com.example.studentmanagement.course.dto.EnrollmentResponse;
import com.example.studentmanagement.course.entity.Course;
import com.example.studentmanagement.course.entity.Enrollment;
import com.example.studentmanagement.course.exception.ConflictException;
import com.example.studentmanagement.course.exception.CourseNotFoundException;
import com.example.studentmanagement.course.exception.DependencyUnavailableException;
import com.example.studentmanagement.course.exception.StudentNotFoundException;
import com.example.studentmanagement.course.repository.CourseRepository;
import com.example.studentmanagement.course.repository.EnrollmentRepository;
import com.example.studentmanagement.course.resilience.RemoteCallExecutor;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseService {
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final StudentClient students;

    public CourseService(CourseRepository courses, EnrollmentRepository enrollments, StudentClient students) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.students = students;
    }

    public CourseResponse create(CourseRequest request) {
        if (courses.existsByCodeIgnoreCase(request.code())) {
            throw new ConflictException("Course code already exists: " + request.code());
        }
        return CourseResponse.from(courses.save(new Course(request.code(), request.name(), request.credits())));
    }

    @Transactional(readOnly = true)
    public CourseResponse get(Long id) {
        return CourseResponse.from(findCourse(id));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> list() {
        return courses.findAll().stream().map(CourseResponse::from).toList();
    }

    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findCourse(id);
        if (courses.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new ConflictException("Course code already exists: " + request.code());
        }
        course.update(request.code(), request.name(), request.credits());
        return CourseResponse.from(courses.save(course));
    }

    public void delete(Long id) {
        Course course = findCourse(id);
        enrollments.deleteByCourseId(id);
        courses.delete(course);
    }

    public EnrollmentResponse enroll(Long courseId, Long studentId) {
        findCourse(courseId);
        verifyStudentExists(studentId);
        if (enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw new ConflictException("Student " + studentId + " is already enrolled in course " + courseId);
        }
        enrollments.save(new Enrollment(courseId, studentId));
        return new EnrollmentResponse(courseId, studentId, true);
    }

    @Transactional(readOnly = true)
    public List<Long> enrolledStudentIds(Long courseId) {
        findCourse(courseId);
        return enrollments.findByCourseId(courseId).stream().map(Enrollment::getStudentId).toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse enrollment(Long courseId, Long studentId) {
        findCourse(courseId);
        return new EnrollmentResponse(courseId, studentId,
                enrollments.existsByCourseIdAndStudentId(courseId, studentId));
    }

    private Course findCourse(Long id) {
        return courses.findById(id).orElseThrow(() -> new CourseNotFoundException(id));
    }

    private void verifyStudentExists(Long studentId) {
        try {
            RemoteCallExecutor.executeStudentRead(() -> students.getStudent(studentId));
        } catch (FeignException.NotFound exception) {
            throw new StudentNotFoundException(studentId);
        } catch (FeignException | CallNotPermittedException exception) {
            throw new DependencyUnavailableException("Student service");
        }
    }
}
