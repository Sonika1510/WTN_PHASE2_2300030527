# Day 22: ReactJS Evaluation and Backend Integration

A React student-management mini-project connected to the Day 13 Spring Boot `student-service` REST API.

## Start the backend

Follow the infrastructure and environment setup in [`Day-13-Backend/README.md`](../Day-13-Backend/README.md). MySQL and Kafka are needed by the existing student service. Then start Eureka and the student service in separate terminals from the Day 13 folder:

```powershell
mvn -pl eureka-server spring-boot:run
mvn -pl student-service spring-boot:run
```

The student API should be available at `http://localhost:8081/api/students`.

## Start the React app

In another terminal, change to `student-management-ui` and run:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the Vite URL (usually `http://localhost:5173`). The Vite development proxy forwards `/api` to `http://localhost:8081`.

## Included workflows

- Register, list, update, and delete students through the Spring Boot API.
- Search the loaded records by student ID, first name, last name, or email in the browser.
- See loading, empty, success, validation, and backend error states.

The UI follows the backend DTO: `firstName`, `lastName`, and `email`. It does not add unsupported fields such as department. API errors use the backend `message` and `error` fields where available.
