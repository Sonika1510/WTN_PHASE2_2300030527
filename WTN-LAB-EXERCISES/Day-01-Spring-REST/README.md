# Student Management REST API

A Spring Boot application that stores students in memory and exposes CRUD endpoints.

## Run

Requires Java 17 and Maven. From this directory, run:

```bash
mvn spring-boot:run
```

The API is available at `http://localhost:8080/students`. Data is held in memory and resets when the application restarts.

## Endpoints

| Method | Path | Result |
| --- | --- | --- |
| GET | `/students` | List all students |
| GET | `/students/{id}` | Get one student |
| POST | `/students` | Create a student (server assigns `studentId`) |
| PUT | `/students/{id}` | Replace a student |
| DELETE | `/students/{id}` | Delete a student |

Example request body:

```json
{
  "studentName": "Asha Kumar",
  "department": "Computer Science",
  "email": "asha@example.com",
  "marks": 89.5
}
```

Missing student IDs return HTTP 404. Creation returns HTTP 201 and deletion returns HTTP 204.
