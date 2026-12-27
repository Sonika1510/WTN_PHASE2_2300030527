# Day 08 - Independent Microservices

This folder contains three independent Spring Boot applications. Each has its own Maven project, REST API, service/repository layers, and file-backed H2 database. The services exchange no calls and share no database; `studentId` and `courseId` in Marks are reference values only.

## Requirements

- Java 17+
- Maven 3.6+

## Run the services

Run each command from its own service directory in a separate terminal:

```powershell
cd student-service
mvn spring-boot:run
```

```powershell
cd course-service
mvn spring-boot:run
```

```powershell
cd marks-service
mvn spring-boot:run
```

| Service | Port | API base URL | Database |
| --- | ---: | --- | --- |
| Student | 8081 | `http://localhost:8081/api/students` | `student-service/data/students` |
| Course | 8082 | `http://localhost:8082/api/courses` | `course-service/data/courses` |
| Marks | 8083 | `http://localhost:8083/api/marks` | `marks-service/data/marks` |

The database files are created on first startup and persist between runs. Keep each service's working directory as its own project directory so its database remains in that service's `data` folder.

## Postman

Import [`postman/day-08-microservices.postman_collection.json`](postman/day-08-microservices.postman_collection.json) into Postman. Run the Student, Course, and Marks folders independently using the Collection Runner. Each folder contains create, list, get, update, and delete requests, with Postman tests checking response codes and capturing the created record ID for subsequent requests. Run the service corresponding to a folder before running that folder.

The API also supports these manual requests:

| Service | Method | Path | Example request body |
| --- | --- | --- | --- |
| Student | POST/PUT | `/api/students` or `/api/students/{id}` | `{"name":"Ada Lovelace","email":"ada@example.com","department":"Computer Science"}` |
| Course | POST/PUT | `/api/courses` or `/api/courses/{id}` | `{"code":"CS101","title":"Introduction to Computing","description":"Foundations","credits":3}` |
| Marks | POST/PUT | `/api/marks` or `/api/marks/{id}` | `{"studentId":1,"courseId":1,"assessment":"Final","score":92.5}` |

For each service, `GET` on the collection path lists records, `GET /{id}` retrieves one, and `DELETE /{id}` removes it. Missing IDs return 404 and invalid request fields return 400.
