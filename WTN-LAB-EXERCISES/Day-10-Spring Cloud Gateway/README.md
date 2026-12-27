# Day 10 - Spring Cloud Gateway

This project adds a standalone API Gateway for the Day 09 Eureka services. It lives in its own folder; the Day 09 applications are used as backend services and are not changed.

## Requirements

- Java 17+
- Maven 3.6+
- Day 09 Eureka server and the three registered services

## Routes

| Gateway path | Eureka service ID | Direct service URL |
| --- | --- | --- |
| `/api/students/**` | `student-service` | `http://localhost:8081` |
| `/api/courses/**` | `course-service` | `http://localhost:8082` |
| `/api/marks/**` | `marks-service` | `http://localhost:8083` |

The gateway listens on port 8080. Each route uses `lb://` so Spring Cloud LoadBalancer resolves the service ID from Eureka. Paths are forwarded unchanged.

The Gateway starter and server are pinned to Spring Cloud Gateway 4.1.5 to keep them compatible with Spring Boot 3.3.5 and Spring Framework 6.1.x used by this project. After changing this dependency, restart the gateway so Maven runs the rebuilt application.

## Start the system

Start the Day 09 Eureka server and services first, each in its own terminal. From the repository root:

```powershell
cd "Day-09-Netflix OSS and Spring Cloud/eureka-server"
mvn spring-boot:run
```

```powershell
cd "Day-09-Netflix OSS and Spring Cloud/student-service"
mvn spring-boot:run
```

```powershell
cd "Day-09-Netflix OSS and Spring Cloud/course-service"
mvn spring-boot:run
```

```powershell
cd "Day-09-Netflix OSS and Spring Cloud/marks-service"
mvn spring-boot:run
```

Then launch the gateway from the Day 10 project folder in another terminal:

```powershell
cd "Day-10-Spring Cloud Gateway"
mvn spring-boot:run
```

Confirm the service IDs appear at `http://localhost:8761`, and confirm `api-gateway` has also registered. The gateway only needs Eureka to discover backend instances; it will not forward successfully if the target service is absent or unavailable.

## Exercise 3: send requests through the gateway

Use port 8080 as the common base URL for client requests:

```powershell
Invoke-RestMethod http://localhost:8080/api/students
Invoke-RestMethod http://localhost:8080/api/courses
Invoke-RestMethod http://localhost:8080/api/marks
```

The gateway preserves HTTP methods, request bodies, query strings, and the matching `/api/...` path, so the existing CRUD endpoints work through the same base URL. For example:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/students `
  -ContentType 'application/json' `
  -Body '{"name":"Ada Lovelace","email":"ada@example.com","department":"Computer Science"}'
```

Marks requests still require valid student and course IDs, as described in Day 09.

## Exercise 4: verify service discovery routing

1. Open `http://localhost:8761` and verify `STUDENT-SERVICE`, `COURSE-SERVICE`, and `MARKS-SERVICE` are registered.
2. Call all three gateway collection URLs above. Each should return the same response shape as its backend API.
3. Stop one backend service while leaving Eureka and the gateway running, then call its gateway URL again. The call should fail because no healthy registered instance is available. Restart the service; after it registers again, the same gateway URL should work without changing gateway configuration.

This checks that routing uses Eureka service IDs rather than hard-coded backend host ports.

## Exercise 5: direct access vs gateway access

| Service | Direct request | Gateway request |
| --- | --- | --- |
| Students | `http://localhost:8081/api/students` | `http://localhost:8080/api/students` |
| Courses | `http://localhost:8082/api/courses` | `http://localhost:8080/api/courses` |
| Marks | `http://localhost:8083/api/marks` | `http://localhost:8080/api/marks` |

Compare the URLs with:

```powershell
Invoke-RestMethod http://localhost:8081/api/students
Invoke-RestMethod http://localhost:8080/api/students
```

Direct access goes to one service port and is useful for isolated service debugging. Gateway access gives clients one entry point and uses Eureka discovery and client-side load balancing to select a registered instance. Both expose the same backend API behavior; the gateway is not a replacement for starting the services.
