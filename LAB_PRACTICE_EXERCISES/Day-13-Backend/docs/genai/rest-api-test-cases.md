# GenAI exercise 1 — REST API test cases

## Prompt used

> Create REST API test cases for the Student Management Microservices. Include positive, negative, and boundary cases with ID, endpoint, input, expected HTTP status, and expected result.

## Response

| ID | Endpoint | Input | Expected status | Expected result |
|---|---|---|---:|---|
| ST-01 | `POST /api/students` | Valid name and new email | 201 | Student response and `Location` header |
| ST-02 | `POST /api/students` | Existing email | 409 | Consistent duplicate-email error JSON |
| ST-03 | `POST /api/students` | Malformed email | 400 | Validation error; no student is saved |
| ST-04 | `POST /api/students` | Blank first name | 400 | Validation error |
| ST-05 | `GET /api/students/{id}` | Existing ID | 200 | Student response |
| ST-06 | `GET /api/students/{id}` | Unknown ID | 404 | Student-not-found error |
| ST-07 | `GET /api/students` | No body | 200 | Student array |
| ST-08 | `PUT /api/students/{id}` | Valid body, same email | 200 | Updated student |
| ST-09 | `DELETE /api/students/{id}` | Existing ID | 204 | Empty response; `StudentDeleted` event published |
| CO-01 | `POST /api/courses` | Valid code/name, credits 1 | 201 | Course response |
| CO-02 | `POST /api/courses` | Duplicate course code | 409 | Conflict error JSON |
| CO-03 | `POST /api/courses` | Credits 0 or 11 | 400 | Validation error |
| CO-04 | `GET /api/courses/{id}` | Unknown ID | 404 | Course-not-found error |
| EN-01 | `POST /api/courses/{id}/enrollments` | Existing student | 200 | Enrollment response with `enrolled=true` |
| EN-02 | `POST /api/courses/{id}/enrollments` | Same student/course twice | 409 | Duplicate-enrollment error |
| EN-03 | `POST /api/courses/{id}/enrollments` | Unknown student | 404 | Student-not-found error |
| EN-04 | `POST /api/courses/{id}/enrollments` | Student service unavailable | 503 | Dependency-unavailable error; no enrollment |
| MK-01 | `POST /api/marks` | Enrolled student, score 0 | 201 | Mark response; `MarksUpdated` event published |
| MK-02 | `POST /api/marks` | Enrolled student, score 100 | 201 | Mark response |
| MK-03 | `POST /api/marks` | Score -1 or 101 | 400 | Validation error; no mark |
| MK-04 | `POST /api/marks` | Student not enrolled | 400 | Not-enrolled error |
| MK-05 | `POST /api/marks` | Course service unavailable | 503 | Dependency-unavailable error |
| MK-06 | `PUT /api/marks/{id}` | Existing mark and valid request | 200 | Updated mark; `MarksUpdated` event |
| MK-07 | `GET /api/marks?studentId=1&courseId=1` | Seeded pair | 200 | Matching marks array |
| MK-08 | `GET /api/marks/summary?studentId=1&courseId=1` | Seeded pair | 200 | Count, total, percentage, and grade |

## Verification

The case expectations follow the controller mappings, Bean Validation constraints, and service exceptions. MockMvc tests verify student creation/validation, course creation/validation, and marks score boundaries/error JSON; Mockito service tests cover duplicate email, duplicate enrollment, unavailable dependencies, un-enrolled marks, update/not-found, and grade calculation. Run `mvn verify` from this folder to execute them. Docker-backed seeded SQL and its observed output are recorded separately in [sql-queries.md](sql-queries.md).
