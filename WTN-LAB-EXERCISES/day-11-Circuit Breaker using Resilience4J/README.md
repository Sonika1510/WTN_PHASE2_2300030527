# Day 11 - Circuit Breaker using Resilience4J

This standalone exercise adds a circuit breaker to a Student Service call to Course Service. It does not modify Day 09 or Day 10. The Course Service includes a small failure switch so the fallback and circuit states can be observed without stopping or editing another project.

## Requirements

- Java 17+
- Maven 3.6+

## Start the services

Run each application in its own terminal from the repository root:

```powershell
cd "day-11-Circuit Breaker using Resilience4J/course-service"
mvn spring-boot:run
```

```powershell
cd "day-11-Circuit Breaker using Resilience4J/student-service"
mvn spring-boot:run
```

Course Service listens on port 8084. Student Service listens on port 8111.

## Exercise 1 and 2: circuit breaker and fallback

Student Service calls Course Service from `GET /api/students/{studentId}/courses/{courseId}`. The `courseService` Resilience4j circuit breaker is configured with:

| Setting | Value |
| --- | ---: |
| Sliding window | 4 calls |
| Minimum calls before evaluating failures | 4 |
| Failure rate threshold | 50% |
| Time in OPEN state | 15 seconds |
| Test calls allowed in HALF_OPEN | 2 |

The fallback returns HTTP 200 with `source: "fallback"` and `fallback: true`, making the fallback response easy to distinguish from a normal Course Service response.

Start with Course Service healthy and call:

```powershell
Invoke-RestMethod http://localhost:8111/api/students/1/courses/101
```

The response should include `source: "course-service"`.

## Exercise 3 and 4: simulate a failure and verify fallback

Turn on the Course Service failure switch:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8084/admin/failure?enabled=true'
```

Make four Student Service requests. Course Service returns HTTP 503 for these calls; Student Service returns its fallback response:

```powershell
1..4 | ForEach-Object {
  Invoke-RestMethod http://localhost:8111/api/students/1/courses/101
}
```

The response has `source: "fallback"`, `fallback: true`, and a user-facing availability message. Once the failure threshold is reached, subsequent requests are short-circuited and do not call Course Service.

## Exercise 5: observe CLOSED, OPEN, and HALF_OPEN

Check the circuit breaker state through the Student Service Actuator endpoint:

```powershell
Invoke-RestMethod http://localhost:8111/actuator/circuitbreakers
```

- **CLOSED:** Start with Course Service healthy. Calls are sent to Course Service.
- **OPEN:** Enable Course Service failure and make four calls. The configured failure threshold opens the circuit.
- **HALF_OPEN:** Wait 15 seconds after the breaker opens. Automatic transition allows two trial calls. Keep failure enabled to observe the breaker return to OPEN after failed trials.
- **CLOSED again:** Enable the failure switch off, wait until HALF_OPEN, then make two successful calls. The breaker closes after both permitted trial calls succeed.

Turn off simulated failure with:

```powershell
Invoke-RestMethod -Method Post -Uri 'http://localhost:8084/admin/failure?enabled=false'
```

If the breaker is currently OPEN, wait for the 15 second open interval before sending the two recovery calls. The state endpoint may show `CLOSED`, `OPEN`, or `HALF_OPEN` under the `courseService` breaker entry.
