# Day 07: Introduction to Microservices

This exercise implements a **monolithic** Student Management application with
Student, Course, Marks, and Department modules. It is a standalone project and
does not modify the existing day folders.

## Run and test

Requirements: Java 17+ and Maven. H2 runs in memory, so no database setup is
needed. Data is cleared when the application stops.

```shell
mvn clean test
mvn spring-boot:run
```

The REST API runs at `http://localhost:8080`. If another project is using that
port, stop it or add `server.port=8081` to `src/main/resources/application.properties`.

## Modules and APIs

All modules are in the same Spring Boot application and use one H2 database.
Each module has its own controller, service, repository, and model.

| Module | Endpoints | Responsibility |
|---|---|---|
| Department | `/api/departments` | Create, list, retrieve, update, and delete departments |
| Course | `/api/courses` | Create, list, retrieve, update, and delete courses |
| Student | `/api/students` | Student CRUD; a student belongs to a department |
| Marks | `/api/marks` | Marks CRUD; each mark belongs to a student and course |

Create a department and course first, then create a student using its
`departmentId`, then create a mark using the student and course IDs:

```http
POST /api/departments
Content-Type: application/json

{ "name": "Computer Science" }

POST /api/courses
Content-Type: application/json

{ "name": "Java" }

POST /api/students
Content-Type: application/json

{ "name": "Ravi", "email": "ravi@example.com", "departmentId": 1 }

POST /api/marks
Content-Type: application/json

{ "studentId": 1, "courseId": 1, "score": 85 }
```

## Module dependencies

- **Student → Department:** student creation and update resolve the department
  through `DepartmentService`; the student record has a department foreign key.
- **Marks → Student and Course:** mark creation and update resolve both through
  their services; each mark stores student and course foreign keys.
- **Department and Course:** these modules are independent of each other.
- All service calls are in-process Java calls; modules do not use HTTP or a
  message broker to communicate.

## Monolithic architecture

```mermaid
flowchart TB
    Client[REST client]
    subgraph App[One Spring Boot application / one deployable artifact]
        API[REST controllers]
        Student[Student module]
        Course[Course module]
        Marks[Marks module]
        Department[Department module]
        Repos[Spring Data JPA repositories]
        API --> Student
        API --> Course
        API --> Marks
        API --> Department
        Student -->|uses DepartmentService| Department
        Marks -->|uses StudentService| Student
        Marks -->|uses CourseService| Course
        Student --> Repos
        Course --> Repos
        Marks --> Repos
        Department --> Repos
    end
    Repos --> DB[(One shared H2 database)]
    Client --> API
```

The modules are separated by package and responsibility, but are built,
started, and deployed together as one application.

## Monolith vs. microservices

| Aspect | Monolithic architecture | Microservices architecture |
|---|---|---|
| Deployment | One application artifact; release modules together | Multiple independently deployable services |
| Communication | In-process method calls | Network APIs or messaging |
| Data | Often one shared database/schema | Services usually own their data |
| Scaling | Scale the whole application | Scale individual services |
| Changes | A module change can require a full application release | A service can often be changed and released independently |
| Operations | Simpler to build, test, and run initially | More deployment, networking, monitoring, and failure-handling complexity |
| Best fit | Smaller systems and early product stages | Systems that benefit from independent ownership, deployment, or scaling |

Microservices are not automatically better: they add operational and
communication complexity. A modular monolith can keep clear boundaries while
remaining a single deployable application.
