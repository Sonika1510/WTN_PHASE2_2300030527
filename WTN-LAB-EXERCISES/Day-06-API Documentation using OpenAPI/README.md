# Day 06: API Documentation using OpenAPI

This standalone project builds on the Day 04 Student Management API. It adds
Springdoc OpenAPI documentation and keeps the existing student CRUD, query,
validation, and exception-handling behavior. It does not modify or require the
other day folders.

## Run the application

Java 17+ and Maven are required. No external database is needed; the application
uses an isolated in-memory H2 database.

From this directory:

```shell
mvn clean test
mvn spring-boot:run
```

Open [Swagger UI](http://localhost:8080/swagger-ui.html). The OpenAPI document
is available at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).
If port 8080 is already in use, stop the other app or set
`server.port=8081` in `src/main/resources/application.properties`.

## Try the APIs in Swagger UI

Use the **Try it out** button on any operation, enter the parameters/body, and
select **Execute**. Run these operations in order to create a student with a
valid department:

1. `POST /departments` with `{"name":"CSE"}`; note the returned
   `departmentId`.
2. `POST /courses` with `{"name":"Java"}`; note the returned `courseId`.
3. `POST /students` with valid details and the IDs you created:

   ```json
   {
     "studentName": "Ravi",
     "email": "ravi@example.com",
     "marks": 85,
     "address": {
       "street": "MG Road",
       "city": "Vijayawada",
       "pincode": "520001"
     },
     "department": { "departmentId": 1 },
     "courses": [{ "courseId": 1 }]
   }
   ```

4. Try `GET /students`, then `GET /students/{id}` using the returned
   `studentId`.
5. Try `PUT /students/{id}` or `PUT /students/{id}/address`, then
   `DELETE /students/{id}`.

Swagger lists the summaries, parameter descriptions, request/response schemas,
and response codes on each operation. Use the same UI to try the query
endpoints, validation errors, and not-found cases. H2 data is reset when the
application stops.

## API groups

- **Students:** create, retrieve, update, delete, address update, pagination,
  sorting, filtering, search, and aggregate queries.
- **Departments:** create and list.
- **Courses:** create and list.

Student creation returns `201 Created`; student deletion returns
`204 No Content`. Student lookup failures are documented as `404 Not Found`,
validation errors as `400 Bad Request`, and duplicate student data as
`409 Conflict`.
