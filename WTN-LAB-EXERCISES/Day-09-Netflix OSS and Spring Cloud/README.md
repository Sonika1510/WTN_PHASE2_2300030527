# Day 09 - Netflix OSS and Spring Cloud

This exercise contains four separate Spring Boot applications. They are isolated from the Day 08 projects and register with the Eureka server using their application names.

## Requirements

- Java 17+
- Maven 3.6+

## Start the applications

From the Day 09 folder, start each command in its own terminal. Start Eureka before the services:

```powershell
cd eureka-server
mvn spring-boot:run
```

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

| Application | Port | Eureka application name | URL |
| --- | ---: | --- | --- |
| Eureka Discovery Server | 8761 | — | `http://localhost:8761` |
| Student Service | 8081 | `student-service` | `http://localhost:8081/api/students` |
| Course Service | 8082 | `course-service` | `http://localhost:8082/api/courses` |
| Marks Service | 8083 | `marks-service` | `http://localhost:8083/api/marks` |

Open the Eureka URL and check **Instances currently registered with Eureka**. The three service IDs should appear after their initial registration/heartbeat.

## Service-to-service calls

Marks Service uses Spring Cloud OpenFeign clients named `student-service` and `course-service`. Spring Cloud LoadBalancer resolves those service names through Eureka. Creating or updating a mark first checks that the referenced student and course exist. To see the resolved records, call:

```http
GET http://localhost:8083/api/marks/{id}/details
```

Create a student and course first using their service APIs, then use their returned IDs when creating a mark:

```http
POST http://localhost:8081/api/students
Content-Type: application/json

{"name":"Ada Lovelace","email":"ada@example.com","department":"Computer Science"}
```

```http
POST http://localhost:8082/api/courses
Content-Type: application/json

{"code":"CS101","title":"Introduction to Computing","description":"Foundations","credits":3}
```

```http
POST http://localhost:8083/api/marks
Content-Type: application/json

{"studentId":1,"courseId":1,"assessment":"Final","score":92.5}
```

Student, Course, and Marks APIs each support `GET` collection, `GET /{id}`, `POST`, `PUT /{id}`, and `DELETE /{id}`. Each service has its own persistent file-backed H2 database. Marks stores foreign service IDs as values rather than creating cross-service database relationships.
