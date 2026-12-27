# Day 03: JPA Advanced

## Objective

Extend the student management REST API with pagination, sorting, entity relationships, and custom JPQL queries. This project uses its own database, `studentdb_advanced`.

## Tech stack

- Java 17, Spring Boot 3.3.5, Maven
- Spring Web, Spring Data JPA, MySQL Connector/J
- Base package: `com.example.studentmanagement`

## Database and configuration

Create the database in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS studentdb_advanced;
```

Then create lookup rows after the application has started once (Hibernate creates the tables):

```sql
USE studentdb_advanced;
INSERT INTO departments (name) VALUES ('CSE'), ('ECE'), ('IT');
INSERT INTO courses (name) VALUES ('Java'), ('Spring Boot'), ('Database Systems');
```

The same statements are in `sql/setup.sql`. Set `DB_USERNAME`, `DB_PASSWORD` and optionally `DB_URL` in the environment. The default password value is the placeholder `your_password`. The local `src/main/resources/application.properties` is gitignored; `application.properties.example` is safe to copy and edit for your own machine. Never commit a real password.

## Run

From this directory, run:

```bash
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. Hibernate uses `ddl-auto=update` for this learning exercise.

## Entity relationships

```mermaid
erDiagram
    STUDENTS ||--|| ADDRESS : has
    DEPARTMENT ||--o{ STUDENTS : contains
    STUDENTS }o--o{ COURSE : enrolls
```

`students.address_id` is the one-to-one foreign key. `students.department_id` is the many-to-one foreign key. `student_courses` joins students and courses. Inverse relationship collections use `@JsonIgnore` to prevent recursive JSON.

## Endpoints and Postman examples

All successful GET/POST calls return `200 OK` unless noted. POST calls below return `200 OK` with the saved entity. Invalid department or course IDs in a student request return `400 Bad Request`. For JSON POST calls select `Body > raw > JSON`.

| Method and URL | Purpose | Expected status |
|---|---|---|
| `POST /departments` | Create department | 200 |
| `GET /departments` | List departments | 200 |
| `POST /courses` | Create course | 200 |
| `GET /courses` | List courses | 200 |
| `POST /students` | Create student with relations | 200 |
| `PUT /students/{id}/address` | Update the address for a student (creates one if missing) | 200 |
| `GET /students` | List students | 200 |
| `GET /students/page?page=0&size=5` | Page students | 200 |
| `GET /students/sort/name?direction=asc` | Sort by student name | 200 |
| `GET /students/sort/marks?direction=desc` | Sort by marks | 200 |
| `GET /students/department?name=CSE&page=0&size=5` | Department page | 200 |
| `GET /students/marks/above?value=80` | Marks greater than value, descending | 200 |
| `GET /students/search?keyword=rav` | Case-insensitive name search | 200 |
| `GET /students/marks/between?min=60&max=90` | Marks in range | 200 |
| `GET /students/city?city=Vijayawada` | Match address city | 200 |
| `GET /students/course?name=Java` | Students in course | 200 |
| `GET /students/marks/average` | Average marks | 200 |
| `GET /students/department/counts` | Student count per department | 200 |

Example bodies:

`POST http://localhost:8080/departments`

```json
{ "name": "CSE" }
```

`POST http://localhost:8080/courses`

```json
{ "name": "Java" }
```

`POST http://localhost:8080/students` (replace IDs with values returned from the department and course POST requests):

```json
{
  "studentName": "Ravi",
  "email": "ravi@example.com",
  "marks": 85,
  "address": { "street": "MG Road", "city": "Vijayawada", "pincode": "520001" },
  "department": { "departmentId": 1 },
  "courses": [{ "courseId": 1 }, { "courseId": 2 }]
}
```

The student example also seeds query testing. Try the GET URLs above with the provided query parameter values. Empty result sets return `200 OK` with an empty list; the average is `null` when there are no students.

To update an existing student's address, send `PUT http://localhost:8080/students/1/address` with the address fields:

```json
{
  "street": "New Street",
  "city": "Vijayawada",
  "pincode": "520002"
}
```

## Verify schema and foreign keys in MySQL

```sql
USE studentdb_advanced;
SHOW TABLES;
DESCRIBE students;
DESCRIBE addresses;
DESCRIBE departments;
DESCRIBE courses;
DESCRIBE student_courses;

SELECT TABLE_NAME, COLUMN_NAME, CONSTRAINT_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'studentdb_advanced'
  AND REFERENCED_TABLE_NAME IS NOT NULL;
```

The entity tables are `students`, `addresses`, `departments`, and `courses`. The required relationship columns and join table are `students.address_id`, `students.department_id`, and `student_courses`.

## Common errors and fixes

- **Infinite JSON recursion:** Keep `@JsonIgnore` on `Department.students` and `Course.students`. Those are the inverse sides; forward data remains visible in student JSON.
- **LazyInitializationException:** Do not serialize inverse relationship collections after the persistence session closes. This exercise ignores those inverse lists; for richer response shapes, use DTOs and fetch the needed relationship in a transaction.
- **No property found for a derived query:** Derived query names must follow Java entity property names. `findByDepartment_Name` means `Student.department.name`; changing a field name requires changing the repository method too.
- **TransientObjectException / missing department or course:** Create departments and courses first, then send their IDs in the student request. The controller resolves each ID and returns 400 when it does not exist.
- **Access denied / cannot connect to MySQL:** Check that MySQL is running, `studentdb_advanced` exists, and `DB_USERNAME`/`DB_PASSWORD` match your local account.

## Screenshots to take

Save screenshots under `screenshots/`:

1. Successful Maven application startup.
2. MySQL showing `studentdb_advanced` tables and relationship foreign keys.
3. Successful department and course creation in Postman.
4. Student creation response with nested address, department, and courses.
5. Page and sort endpoint responses.
6. JPQL query responses (search, marks, city, course, average, department counts).
