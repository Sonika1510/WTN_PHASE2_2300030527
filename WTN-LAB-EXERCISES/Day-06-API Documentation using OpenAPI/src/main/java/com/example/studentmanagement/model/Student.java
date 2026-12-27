package com.example.studentmanagement.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "students")
@Schema(name = "Student", description = "Student details and associated department, address, and courses.")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Generated student ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long studentId;
    @NotBlank(message = "Student name cannot be empty")
    @Schema(description = "Student's full name", example = "Ravi", requiredMode = Schema.RequiredMode.REQUIRED)
    private String studentName;
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    @Schema(description = "Unique, valid email address", example = "ravi@example.com",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;
    @NotNull(message = "Marks are required")
    @Min(value = 0, message = "Marks must be between 0 and 100")
    @Max(value = 100, message = "Marks must be between 0 and 100")
    @Schema(description = "Marks from 0 to 100 inclusive", example = "85",
        minimum = "0", maximum = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double marks;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", unique = true)
    @Schema(description = "Optional student address")
    private Address address;
    @NotNull(message = "Department cannot be empty")
    @ManyToOne
    @JoinColumn(name = "department_id")
    @Schema(description = "Department reference; use an existing department ID",
        requiredMode = Schema.RequiredMode.REQUIRED)
    private Department department;
    @ManyToMany
    @JoinTable(name = "student_courses",
        joinColumns = @JoinColumn(name = "student_id"),
        inverseJoinColumns = @JoinColumn(name = "course_id"))
    @Schema(description = "Course references; use existing course IDs")
    private List<Course> courses = new ArrayList<>();

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Double getMarks() { return marks; }
    public void setMarks(Double marks) { this.marks = marks; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses; }
}
