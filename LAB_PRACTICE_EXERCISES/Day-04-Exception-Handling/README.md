# Day 04: Exception Handling and REST API Validation

This project extends Day-03 JPA Advanced with Spring validation, service-layer
business checks, consistent REST error responses, and student CRUD operations.
The existing pagination, sorting, JPQL searches, and Address/Department/Course
relationships are retained.

## Technology

- Java 17 and Spring Boot 3.3.5 (`jakarta.validation`)
- Spring Web, Spring Data JPA, MySQL Connector/J, Spring Boot Validation
- Base package: `com.example.studentmanagement`

## Setup and run

Create `studentdb_advanced` in MySQL and create the Department/Course lookup
rows as described in [`sql/setup.sql`](sql/setup.sql). The app reads
`DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the environment. The default
URL is `jdbc:mysql://localhost:3306/studentdb_advanced?createDatabaseIfNotExist=true`.

From this directory:

```shell
mvn clean test
```

In PowerShell, set your local MySQL credentials before starting the app (replace
the password placeholder locally; do not commit it):

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Use JSON request bodies with
`Content-Type: application/json`.

## Student request

The existing relationship format is unchanged. For example, use department and
course IDs created through their respective endpoints:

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

`studentName`, `email`, and `department.name` are non-blank; a Department
relationship is required and email must be valid. Marks are required and must
be between 0 and 100 inclusive. Validation rejects invalid request bodies,
and the service repeats the marks range check for business-level protection.
Student email and explicitly supplied student IDs must be unique.

## Endpoints

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/students` | Create student | 201 Created |
| GET | `/students` | List students | 200 OK |
| GET | `/students/{id}` | Get one student | 200 OK |
| PUT | `/students/{id}` | Replace student | 200 OK |
| DELETE | `/students/{id}` | Delete student | 204 No Content |
| PUT | `/students/{id}/address` | Update/create address | 200 OK |
| GET | `/students/page?page=0&size=5` | Paginate students | 200 OK |
| GET | `/students/sort/name?direction=asc` | Sort by name | 200 OK |
| GET | `/students/sort/marks?direction=desc` | Sort by marks | 200 OK |
| GET | `/students/department?name=CSE&page=0&size=5` | Page by department | 200 OK |
| GET | `/students/marks/above?value=80` | Students above marks | 200 OK |
| GET | `/students/search?keyword=rav` | Search names | 200 OK |
| GET | `/students/marks/between?min=60&max=90` | Marks range | 200 OK |
| GET | `/students/city?city=Vijayawada` | Search by address city | 200 OK |
| GET | `/students/course?name=Java` | Search by course name | 200 OK |
| GET | `/students/marks/average` | Average marks | 200 OK |
| GET | `/students/department/counts` | Count students by department | 200 OK |
| POST | `/departments` | Create department | 200 OK |
| GET | `/departments` | List departments | 200 OK |
| POST | `/courses` | Create course | 200 OK |
| GET | `/courses` | List courses | 200 OK |

The Day-03 API accepted successful student POSTs with `200 OK`; create now
returns `201 Created` as required. All previous student query paths and the
address update path remain available.

## Error response format

All errors use this JSON shape. `validationErrors` is present when field-level
details apply and otherwise is `null`.

```json
{
  "timestamp": "2026-12-19T08:41:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/students",
  "validationErrors": {
    "studentName": "Student name cannot be empty"
  }
}
```

| Case | Status | Example response details |
|---|---:|---|
| Student ID does not exist | 404 | `"error":"Not Found","message":"Student not found: 404"` |
| Duplicate email or student ID | 409 | `"error":"Conflict","message":"A student with this email already exists"` |
| Marks outside range (service check) | 400 | `"error":"Bad Request","message":"Marks must be between 0 and 100"` |
| Bean validation failure | 400 | `"validationErrors":{"studentName":"Student name cannot be empty"}` |
| Constraint violation | 400 | `"message":"Constraint validation failed"` |
| Malformed JSON | 400 | `"message":"Malformed or unreadable JSON request"` |
| Invalid path/query parameter type | 400 | `"message":"Invalid value for 'id'"` |
| Unexpected server error | 500 | `"message":"An unexpected error occurred"` |

Example duplicate response:

```json
{
  "timestamp": "2026-12-19T08:41:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "A student with this email already exists",
  "path": "/students",
  "validationErrors": null
}
```

The generic 500 response deliberately contains no stack trace or internal
exception detail.

## Postman test checklist

For student create/update requests use the valid JSON example above and replace
relationship IDs with existing values.

- [ ] Create a Department and a Course; list both resources.
- [ ] Create a valid Student; verify `201 Created` and the generated ID.
- [ ] Get that Student by ID; verify `200 OK`.
- [ ] Update the Student with `PUT /students/{id}`; verify `200 OK`.
- [ ] Update its address with `PUT /students/{id}/address`.
- [ ] List Students and exercise page, name/marks sorting, department page,
      marks-above, name search, marks-between, city, course, average, and
      department-count endpoints.
- [ ] Delete the Student; verify `204 No Content`.
- [ ] GET, PUT, and DELETE a nonexistent student ID; each should return 404.
- [ ] POST a second student using an existing email; verify 409.
- [ ] POST a student using an existing explicit `studentId`; verify 409.
- [ ] POST with a blank name, blank/invalid email, missing marks, marks `-1`,
      marks `101`, or a blank Department name; verify 400 and validation
      details. Marks `0` and `100` should be accepted.
- [ ] Send malformed JSON; verify 400.
- [ ] Request `/students/abc`; verify 400 rather than 500.
- [ ] Try an invalid sort direction; verify 400.
- [ ] Service-level marks and duplicate-update behavior is also covered by
      `StudentServiceTest`, since request validation rejects out-of-range
      marks before the service is called.

Save Postman screenshots in `screenshots/`.
