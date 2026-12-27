package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Address;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for student CRUD and the Day-03 query features. */
@RestController
@RequestMapping("/students")
@Tag(name = "Students", description = "Create, retrieve, update, delete, and search students.")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a student", description = "Creates a student and returns its generated ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Student created",
            content = @Content(schema = @Schema(implementation = Student.class))),
        @ApiResponse(responseCode = "400", description = "Request validation failed",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Student ID or email already exists",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class)))
    })
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        Student created = service.create(student);
        return ResponseEntity.created(URI.create("/students/" + created.getStudentId())).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student", description = "Returns one student by student ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student found",
            content = @Content(schema = @Schema(implementation = Student.class))),
        @ApiResponse(responseCode = "400", description = "Invalid student ID",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class)))
    })
    public Student get(@Parameter(description = "ID of the student to retrieve", example = "1")
                       @PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a student", description = "Updates all editable fields for an existing student.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student updated",
            content = @Content(schema = @Schema(implementation = Student.class))),
        @ApiResponse(responseCode = "400", description = "Request validation failed",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Student ID or email already exists",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class)))
    })
    public Student update(
        @Parameter(description = "ID of the student to update", example = "1") @PathVariable Long id,
        @Valid @RequestBody Student student
    ) {
        return service.update(id, student);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student", description = "Deletes the student with the specified ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Student deleted"),
        @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
        @Parameter(description = "ID of the student to delete", example = "1") @PathVariable Long id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/address")
    @Operation(summary = "Update a student's address", description = "Creates or replaces the address for an existing student.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Address updated",
            content = @Content(schema = @Schema(implementation = Student.class))),
        @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = com.example.studentmanagement.exception.ErrorResponse.class)))
    })
    public Student updateAddress(
        @Parameter(description = "ID of the student", example = "1") @PathVariable Long id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Address fields to create or update",
            required = true,
            content = @Content(schema = @Schema(implementation = Address.class))
        ) @RequestBody Address updatedAddress
    ) {
        return service.updateAddress(id, updatedAddress);
    }

    @GetMapping
    @Operation(summary = "List students", description = "Returns all students.")
    @ApiResponse(responseCode = "200", description = "Students returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    public List<Student> all() {
        return service.findAll();
    }

    @GetMapping("/page")
    @Operation(summary = "Get a page of students", description = "Returns students using zero-based pagination.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page returned"),
        @ApiResponse(responseCode = "400", description = "Invalid page or size parameter")
    })
    public Page<Student> page(
        @Parameter(description = "Zero-based page index", example = "0")
        @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Number of students per page", example = "5")
        @RequestParam(defaultValue = "5") int size
    ) {
        return service.page(page, size);
    }

    @GetMapping("/sort/name")
    @Operation(summary = "Sort students by name", description = "Returns students sorted by name in the requested direction.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Students sorted",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class)))),
        @ApiResponse(responseCode = "400", description = "Direction must be asc or desc")
    })
    public List<Student> sortName(
        @Parameter(description = "Sort direction: asc or desc", example = "asc")
        @RequestParam(defaultValue = "asc") String direction
    ) {
        return service.sortName(direction);
    }

    @GetMapping("/sort/marks")
    @Operation(summary = "Sort students by marks", description = "Returns students sorted by marks in the requested direction.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Students sorted",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class)))),
        @ApiResponse(responseCode = "400", description = "Direction must be asc or desc")
    })
    public List<Student> sortMarks(
        @Parameter(description = "Sort direction: asc or desc", example = "desc")
        @RequestParam(defaultValue = "desc") String direction
    ) {
        return service.sortMarks(direction);
    }

    @GetMapping("/department")
    @Operation(summary = "Find students by department", description = "Returns a page of students in the named department.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page returned"),
        @ApiResponse(responseCode = "400", description = "Invalid page parameters")
    })
    public Page<Student> byDepartment(
        @Parameter(description = "Department name", example = "CSE") @RequestParam String name,
        @Parameter(description = "Zero-based page index", example = "0")
        @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Number of students per page", example = "5")
        @RequestParam(defaultValue = "5") int size
    ) {
        return service.byDepartment(name, page, size);
    }

    @GetMapping("/marks/above")
    @Operation(summary = "Find students above a marks value")
    @ApiResponse(responseCode = "200", description = "Matching students returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    public List<Student> above(
        @Parameter(description = "Minimum marks, exclusive", example = "80") @RequestParam double value
    ) {
        return service.above(value);
    }

    @GetMapping("/search")
    @Operation(summary = "Search students by name")
    @ApiResponse(responseCode = "200", description = "Matching students returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    public List<Student> search(
        @Parameter(description = "Name text to search for", example = "Rav") @RequestParam String keyword
    ) {
        return service.search(keyword);
    }

    @GetMapping("/marks/between")
    @Operation(summary = "Find students within a marks range")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Matching students returned",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class)))),
        @ApiResponse(responseCode = "400", description = "Invalid marks parameter")
    })
    public List<Student> between(
        @Parameter(description = "Minimum marks, inclusive", example = "60") @RequestParam double min,
        @Parameter(description = "Maximum marks, inclusive", example = "90") @RequestParam double max
    ) {
        return service.between(min, max);
    }

    @GetMapping("/city")
    @Operation(summary = "Find students by address city")
    @ApiResponse(responseCode = "200", description = "Matching students returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    public List<Student> city(
        @Parameter(description = "City name", example = "Vijayawada") @RequestParam String city
    ) {
        return service.city(city);
    }

    @GetMapping("/course")
    @Operation(summary = "Find students by course name")
    @ApiResponse(responseCode = "200", description = "Matching students returned",
        content = @Content(array = @ArraySchema(schema = @Schema(implementation = Student.class))))
    public List<Student> course(
        @Parameter(description = "Course name", example = "Java") @RequestParam String name
    ) {
        return service.course(name);
    }

    @GetMapping("/marks/average")
    @Operation(summary = "Get average student marks")
    @ApiResponse(responseCode = "200", description = "Average marks returned",
        content = @Content(schema = @Schema(type = "number", format = "double")))
    public Double average() {
        return service.average();
    }

    @GetMapping("/department/counts")
    @Operation(summary = "Count students by department",
        description = "Returns rows containing department name and student count.")
    @ApiResponse(responseCode = "200", description = "Department counts returned")
    public List<Object[]> departmentCounts() {
        return service.departmentCounts();
    }
}
