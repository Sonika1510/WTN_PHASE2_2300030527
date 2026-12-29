# Architecture

Each business service owns its schema and tables. Calls that need another service's information use REST through Eureka and OpenFeign; no service reads another service's tables. Only the course service stores enrollments. Marks-service calls the course-service enrollment endpoint before writing a mark.

```mermaid
flowchart LR
    Client[Postman / Client] -->|REST :8080| Gateway[API Gateway]
    Gateway -->|lb://student-service| Student[Student Service :8081]
    Gateway -->|lb://course-service| Course[Course Service :8082]
    Gateway -->|lb://marks-service| Marks[Marks Service :8083]
    Student -. registers .-> Eureka[Eureka :8761]
    Course -. registers .-> Eureka
    Marks -. registers .-> Eureka
    Gateway -. discovers .-> Eureka
    Course -->|OpenFeign: student lookup| Student
    Marks -->|OpenFeign: enrollment check| Course
    Student -->|StudentRegistered / StudentDeleted| Kafka[(Kafka)]
    Marks -->|MarksUpdated| Kafka
    Kafka -->|StudentDeleted| Consumer[Marks cleanup consumer]
    Consumer -->|idempotent deletion| Marks
    Student --> StudentDB[(student_db)]
    Course --> CourseDB[(course_db)]
    Marks --> MarksDB[(marks_db)]
```

## Resilience and messaging

- The course and marks services wrap safe, idempotent Feign GET calls with a Resilience4j circuit breaker and a three-attempt retry for timeouts/5xx errors. 404 is not retried. Feign connect/read timeouts are 1s/2s. An open circuit or failed remote call maps to an explicit 503 error.
- Student registration/deletion and mark writes publish JSON events to Kafka. The marks consumer handles `StudentDeleted` by deleting a student's local marks.
- The consumer stores each processed event ID in `processed_events` in the same transaction as cleanup. Re-delivery is therefore a no-op. Its error handler retries with exponential backoff and publishes exhausted records to `student.deleted.DLT`.
- Events use UUID event IDs. The synchronous producer timeout surfaces broker failures as 503; no success response is fabricated when a dependency is down.
