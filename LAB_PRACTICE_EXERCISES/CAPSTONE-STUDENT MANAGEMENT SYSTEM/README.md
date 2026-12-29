# Capstone - End-to-End Full Stack Application

Build and run a student academic portal as a team or individual project. Students can view their courses and marks; faculty can manage marks; administrators can manage student profiles and the academic catalog.

This folder contains the capstone exercise brief and a complete sample implementation. The earlier day labs remain independent and can be used as reference material.

## Learning outcomes

By the end of the capstone, you should be able to:

- Design a full-stack system and document its data, APIs, and event flows.
- Build REST microservices with Spring Boot, Spring Data JPA, and MySQL.
- Discover and route services with Eureka and Spring Cloud Gateway.
- Protect APIs with JWT authentication and role-based authorization.
- Build a React or Angular frontend and connect it to REST APIs.
- Use Kafka for asynchronous notifications and Resilience4J for remote-call failures.
- Verify behavior with automated tests, API tooling, and a live demonstration.

## Prerequisites

- Java 17 or later and Maven 3.9+
- MySQL 8+
- Docker Desktop with Docker Compose (for Kafka and optional local MySQL)
- Node.js LTS and npm
- Postman
- Basic familiarity with Spring Boot, React or Angular, REST, and SQL

## Project structure

```text
Capstone - End-to-End Full Stack Application/
|-- frontend/                 # React or Angular application
|-- backend/
|   |-- auth-service/          # Login, JWT issuance, and user roles
|   |-- student-service/       # Student profiles and registration events
|   |-- course-service/        # Course catalog and enrollments
|   |-- marks-service/         # Assessment marks and result summaries
|   |-- notification-service/  # Kafka event consumer and notifications
|   |-- api-gateway/           # Single client entry point and routing
|   |-- eureka-server/         # Service registry
|   `-- capstone-security/     # Shared JWT verification
|-- docker-compose.yml        # Local MySQL and Kafka
|-- database/                 # Starter schema and database notes
|-- docs/                     # Architecture and project documentation
|-- postman/                  # API collection for manual verification
```

The service boundaries are a suggested design. Keep each service responsible for its own data; do not use cross-service database joins or foreign keys. A service-to-service lookup should use a REST API, and a notification workflow should use Kafka.

## Run locally

### Requirements

- Java 21 and Maven 3.9+
- Node.js 20+ and npm
- Docker Desktop with the Linux container engine running

### Configure local secrets

Copy `.env.example` to `.env`. Replace all local-only password placeholders, especially `JWT_SECRET` (at least 32 bytes). Do not commit `.env`. Configure the `CAPSTONE_*_PASSWORD` entries for the local bootstrap accounts; use those same credentials on the login screen. Student bootstrap account is associated with student ID 1.

Each PowerShell terminal that starts a Java service must import `.env` into its process environment:

```powershell
. .\scripts\Import-LocalEnv.ps1
```

### Start database and Kafka

From this folder:

```powershell
docker compose up -d mysql kafka
docker compose ps
```

On the first MySQL startup, the SQL scripts create service-owned databases and seed students, courses, enrollments, and marks. Database init scripts run only when the MySQL data volume is empty.

### Start backend services

From this folder, run the launcher in PowerShell. It imports `.env`, installs the Maven reactor modules, then starts Eureka, the backend services, and the frontend with logs in the ignored `runtime-logs/` folder:

```powershell
.\scripts\Start-Stack.ps1
```

Wait for the services to register at `http://localhost:8761`, then open the frontend at `http://localhost:5173`.

To stop only the capstone app processes, run `.\scripts\Stop-Stack.ps1`. Stop MySQL/Kafka separately with `docker compose down`.

### Start the frontend

In another terminal:

```powershell
cd frontend
npm ci
npm run dev
```

Open the Vite URL printed in the terminal (normally `http://localhost:5173`). The browser uses the gateway through the Vite `/api` proxy. Access tokens are held in frontend memory and are not written to localStorage.

### Ports

| Component | Port |
|---|---:|
| Frontend | 5173 |
| API Gateway | 8080 |
| Student Service | 8081 |
| Course Service | 8082 |
| Marks Service | 8083 |
| Auth Service | 8084 |
| Notification Service | 8085 |
| Eureka | 8761 |
| MySQL | 13306 |
| Kafka | 9092 |

### Build and tests

```powershell
mvn verify
cd frontend
npm run build
```

The Java tests run without MySQL or Kafka; a running Docker stack is required for end-to-end testing and the interactive demonstration. The Postman starter collection is in [postman/capstone.postman_collection.json](postman/capstone.postman_collection.json).

### Demonstration captures

- [Admin dashboard](screenshots/01-dashboard.png)
- [Course catalog](screenshots/02-course-catalog.png)
- [Assessment results](screenshots/03-assessment-results.png)
- [Working project video](screenshots/campusly-capstone-demo.webm)
- [Recording script](screenshots/record-campusly-demo.js)

### Stop local infrastructure

```powershell
docker compose down
```

`docker compose down -v` removes the MySQL and Kafka data volumes as well; use it only when you intentionally want to reset local data.

## Capstone setup and architecture

### Exercise 1: select the capstone project

Use the Student Academic Portal described above, or get instructor approval for a project with comparable scope. Agree on the actors, user stories, and what is explicitly out of scope.

**Submit:** a one-page project introduction, problem statement, and prioritized user-story list.

### Exercise 2: prepare the system architecture

Create a component diagram and a deployment/runtime view. Identify synchronous REST calls, asynchronous Kafka flows, trust boundaries, and which service owns each database.

**Submit:** an architecture diagram (Mermaid, draw.io, or equivalent) and a short explanation of the main request and event flows.

### Exercise 3: identify the system contracts

Use [docs/architecture.md](docs/architecture.md) as a starting blueprint. Review or change the proposed frontend modules, services, tables, endpoints, and Kafka events with your instructor before implementation.

**Submit:** an updated architecture/data/API/event design and a list of design decisions.

### Exercise 5: create the application folders

Use the project structure above. Keep the frontend and backend as separate projects. Each backend service should have its own `pom.xml`, configuration, tests, and owned schema. Store credentials outside source control.

**Submit:** a repository that builds or starts each selected component independently, plus a short setup guide.

## Backend microservices development

1. Implement student registration and profile CRUD in `student-service`.
2. Implement course catalog CRUD and enrollment operations in `course-service`.
3. Implement assessment marks and result summaries in `marks-service`.
4. Map entities with Spring Data JPA and validate API request DTOs.
5. Configure MySQL using the starter design in [database/schema.sql](database/schema.sql), or document and submit your equivalent migrations.
6. Expose REST APIs matching the approved contract in the architecture document.
7. Exercise successful, invalid, duplicate, missing-resource, and dependency-failure cases using Postman.

**Acceptance checks:** service-owned tables, meaningful HTTP status codes, validation, stable JSON responses, and no credentials committed to the repository.

## Microservices communication and security

1. Register the application services with Eureka and verify each service appears in the registry.
2. Configure Spring Cloud Gateway routes so the frontend uses a single API base URL.
3. Implement the course-to-student and marks-to-enrollment REST calls, with explicit timeout and failure behavior.
4. Implement JWT verification for protected APIs. Do not rely on the gateway alone: services must also reject invalid or missing tokens.
5. Implement login and role checks for `ADMIN`, `FACULTY`, and `STUDENT`.
6. Test allowed, unauthenticated, and authenticated-but-forbidden requests.

**Minimum authorization expectations:**

| Action | ADMIN | FACULTY | STUDENT |
|---|---:|---:|---:|
| Manage users and courses | Yes | No | No |
| View course catalog | Yes | Yes | Yes |
| Manage enrollments | Yes | No | Own enrollment |
| Create or update marks | Yes | Yes | No |
| View marks | Yes | Assigned courses | Own marks |

Never trust a client-supplied student ID to establish ownership. Derive the authenticated principal from the verified token and enforce ownership in the backend.

## Frontend development using Angular or React

Choose one framework for `frontend/`; both are not required.

1. Create a login page with accessible labels and useful validation messages.
2. Create the student registration/profile page.
3. Create a student dashboard with enrolled courses and marks.
4. Create a course management page with role-appropriate actions.
5. Create a marks management page for authorized faculty.
6. Integrate the pages with the gateway REST APIs and show loading, empty, and error states.
7. Use a defensible token strategy: keep short-lived access tokens in memory where practical; use an HttpOnly, Secure, SameSite refresh-token cookie if refresh tokens are implemented. Do not store long-lived credentials in localStorage. Document any different approach and its risks.

**Acceptance checks:** protected routes follow the signed-in role, form validation is usable, API errors are visible, and the UI does not treat a hidden button as authorization.

## Kafka integration and advanced features

1. Configure a Kafka producer and consumer.
2. Publish a `StudentRegistered` event after a student registration succeeds.
3. Consume that event in `notification-service` and create or log a notification.
4. Publish and consume at least one additional useful event, such as `MarksUpdated`.
5. Add a Resilience4J circuit breaker around a remote dependency call.
6. Stop a dependency and verify the circuit/failure response; restart it and verify recovery.

**Acceptance checks:** event payloads are versionable and contain an event ID; consumers are safe against duplicate delivery; failures are observable and do not return fabricated success responses.

## Testing, debugging, and GenAI

1. Write JUnit tests for service behavior and validation.
2. Use Mockito to isolate service dependencies and test failure paths.
3. Test frontend forms, validation, and role-based views.
4. Test REST APIs with the Postman collection and automated API tests where practical.
5. Reproduce and document one frontend/backend integration issue, its diagnosis, and the fix.
6. Use GenAI only as an assistant for code explanation, debugging suggestions, test-case generation, API documentation, or code review. Verify generated output, run tests, and do not provide secrets or private data to a model.

## Final capstone demonstration and evaluation

Every student or team should demonstrate:

1. Project introduction and problem statement.
2. Architecture diagram and service responsibilities.
3. Database design and data ownership.
4. Frontend flows for the selected roles.
5. Backend REST APIs through the gateway.
6. Microservice-to-microservice communication.
7. JWT authentication and role-based authorization, including a rejected request.
8. Kafka event publication and consumption.
9. Circuit-breaker behavior while a dependency is unavailable and after recovery.
10. Tests, debugging evidence, and project documentation.

## Final submission checklist

- [ ] Complete source code and run/setup instructions
- [ ] Database SQL scripts or migrations
- [ ] Postman collection with example requests and auth scenarios
- [ ] Architecture diagram and database design
- [ ] Project documentation, including API and event contracts
- [ ] Screenshots of the key application flows
- [ ] Demonstration video or scheduled live demonstration

## Suggested evaluation rubric

| Area | Weight |
|---|---:|
| Architecture, data ownership, and documentation | 15% |
| Backend APIs, persistence, and validation | 20% |
| Service discovery, gateway, and communication | 15% |
| Authentication and authorization | 15% |
| Frontend usability and integration | 15% |
| Kafka and resilience behavior | 10% |
| Automated tests and demonstration | 10% |

See [docs/architecture.md](docs/architecture.md) for the initial architecture, data, API, and event blueprint.
