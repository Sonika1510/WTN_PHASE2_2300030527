# Day 29: Angular Services and Dependency Injection

This day contains an injectable in-memory CRUD service and a standalone component that consumes it. The integrated HTTP service is also available in [Day 24](../Day-24-angular/student-angular-app/).

## Exercises

- Injectable `StudentService` with `getStudents`, `getStudentById`, `addStudent`, `updateStudent`, and `deleteStudent`.
- Injects the service into student pages using Angular's `inject` API.
- Keeps student records in the Spring Boot REST API rather than a component-local array.

## Source map

- [Student service](student.service.ts)
- [Student model](student.model.ts)
- [Service consumer component](student.component.ts)
- [Bootstrap entry point](main.ts)

## Screenshot

![Student service-backed directory](screenshots/service-backed-directory.png)

The service is provided at root and can be injected into components. Its in-memory implementation keeps the CRUD exercise runnable without a backend; Day 24 demonstrates the `HttpClient` version.
