# Student Management Microservices

A Java 21 / Maven multi-module example using Spring Boot 4.2.1 and Spring Cloud 2026.0.1. The Spring Cloud release notes identify 2026.0 as based on Spring Boot 4.2; the current 2026.0.1 service release is used here.

## Requirements

- Java 21
- Maven 3.9+
- Docker Desktop with Docker Compose

## Setup and run

Run commands from this folder.

1. Copy `.env.example` to `.env` and replace every placeholder with a local-only password. Keep `.env` local.
2. Start the local infrastructure:

   ```powershell
   docker compose up -d mysql kafka
   docker compose ps
   ```

3. In each terminal where you run a Java service, load `.env` into that process. Spring Boot does not load `.env` files by itself. Run this PowerShell function once per terminal:

   ```powershell
   function Import-LocalEnv {
     Get-Content .env | ForEach-Object {
       if ($_ -match '^\s*([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
         [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
       }
     }
   }
   Import-LocalEnv
   ```

   Each service reads the standard `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` Spring properties, with service-specific environment names as fallback. Its local connection settings are in `.env`. Each database account is limited to its own schema.
4. Start each application in a separate terminal, in this order:

   ```powershell
   mvn -pl eureka-server spring-boot:run
   mvn -pl api-gateway spring-boot:run
   mvn -pl student-service spring-boot:run
   mvn -pl course-service spring-boot:run
   mvn -pl marks-service spring-boot:run
   ```

   Set the matching generic variables in that terminal before starting its service if you want to use the standard names directly. For example, for `student-service`, assign `DB_URL` from `STUDENT_DB_URL`, `DB_USERNAME` from `STUDENT_DB_USER`, and `DB_PASSWORD` from `STUDENT_DB_PASSWORD`. The service-specific fallback names work without that extra mapping.

   Wait for Eureka at `http://localhost:8761` to show the service registrations before sending requests. Course enrollment depends on the student service; marks operations depend on course enrollment and Kafka.
5. To stop the infrastructure after use:

   ```powershell
   docker compose down
   ```

   `docker compose down -v` also removes the local MySQL/Kafka data volumes.

## Services and ports

| Module | Port | Purpose |
|---|---:|---|
| eureka-server | 8761 | Service registry |
| api-gateway | 8080 | Gateway routes via Eureka/LoadBalancer |
| student-service | 8081 | Student CRUD |
| course-service | 8082 | Course CRUD and enrollments |
| marks-service | 8083 | Marks and result summaries |
| MySQL | 13306 | `student_db`, `course_db`, `marks_db` |
| Kafka | 9092 | Student and marks events |

Swagger UI is available directly on each REST service:

- `http://localhost:8081/swagger-ui/index.html` — students
- `http://localhost:8082/swagger-ui/index.html` — courses/enrollments
- `http://localhost:8083/swagger-ui/index.html` — marks/results

OpenAPI JSON is at `/v3/api-docs` on each service.

## Gateway API

All collection requests in [postman/collection.json](postman/collection.json) use `{{baseUrl}}`, defaulting to `http://localhost:8080`.

| Operation | Method and gateway URL |
|---|---|
| Register student | `POST /api/students` |
| Get/list students | `GET /api/students/{id}` / `GET /api/students` |
| Update/delete student | `PUT /api/students/{id}` / `DELETE /api/students/{id}` |
| Create/list course | `POST /api/courses` / `GET /api/courses` |
| Enroll a student | `POST /api/courses/{courseId}/enrollments` |
| Check enrollment | `GET /api/courses/{courseId}/students/{studentId}/enrollment` |
| Add/update marks | `POST /api/marks` / `PUT /api/marks/{id}` |
| View marks/results | `GET /api/marks?studentId={id}&courseId={id}` / `GET /api/marks/summary?studentId={id}&courseId={id}` |

Example requests:

```powershell
$student = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/students `
  -ContentType 'application/json' `
  -Body '{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com"}'

$course = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/courses `
  -ContentType 'application/json' `
  -Body '{"code":"CS101","name":"Computer Science","credits":3}'

Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/courses/$($course.id)/enrollments" `
  -ContentType 'application/json' -Body "{`"studentId`":$($student.id)}"

Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/marks `
  -ContentType 'application/json' `
  -Body "{`"studentId`":$($student.id),`"courseId`":$($course.id),`"assessment`":`"Final`",`"score`":95}"
```

Validation and domain errors use JSON with `timestamp`, `status`, `error`, `message`, and `path`. Missing resources return 404, invalid payloads 400, duplicates 409, and unavailable dependencies 503. Student and marks writes synchronously confirm Kafka publication; an unavailable Kafka broker returns 503 rather than silently dropping the event.

## Data and tests

`database/schema.sql` creates the three isolated schemas and tables. `database/data.sql` seeds local example rows when the MySQL volume is initialized for the first time. To re-seed from scratch, stop the stack and remove its named volumes with `docker compose down -v`, then start it again.

Run the complete Maven build and tests from this directory:

```powershell
mvn clean verify
```

The service tests include Mockito unit tests for business services and MockMvc controller tests. Kafka consumer idempotency is covered by a focused unit test; Kafka/MySQL are not required to run Maven tests.

See [docs/architecture.md](docs/architecture.md) for the service and event flows and [docs/genai/](docs/genai/) for the evaluation exercises.
