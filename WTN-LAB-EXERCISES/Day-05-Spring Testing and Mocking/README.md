# Day 05: Spring Testing and Mocking

A standalone Student REST API project focused on unit testing with JUnit 5 and
Mockito, plus HTTP integration testing with Spring MockMvc and an in-memory H2
database. This project does not modify or depend on the earlier day folders.

## Exercises covered

- **Exercise 1 and 2:** `StudentServiceTest` covers creating, retrieving,
  missing-student lookup, and deleting students.
- **Exercise 3:** The service tests use Mockito `@Mock`, `@InjectMocks`,
  `when()`, `thenReturn()`, and `verify()`.
- **Exercise 4:** `StudentControllerIntegrationTest` boots the application and
  uses MockMvc against the real service and H2-backed repository. It tests
  student creation, retrieval, 404 handling, and deletion.

## Run tests

From this directory:

```shell
mvn test
```

The app uses an in-memory H2 database, so no external database or credentials
are required.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/students` | Create a student |
| GET | `/students/{id}` | Retrieve a student |
| DELETE | `/students/{id}` | Delete a student |
