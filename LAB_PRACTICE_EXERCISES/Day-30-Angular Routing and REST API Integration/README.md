# Day 30: Angular Routing and REST API Integration

This day contains standalone route, shell, page, service, and bootstrap source files. The integrated app is also available in [Day 24](../Day-24-angular/student-angular-app/).

## Exercises

- Routes for `/home`, `/students`, `/students/:id`, and `/add-student`.
- Navigation with `RouterLink` and page rendering with `RouterOutlet`.
- Dynamic student profiles and CRUD HTTP calls through `HttpClient`.
- Explicit loading, empty, retry, and error states.

## Source map

- [Route definitions](app.routes.ts)
- [Router outlet shell](app.component.ts)
- [Student directory page](students-page.component.ts)
- [Dynamic profile page](student-profile-page.component.ts)
- [REST service](student.service.ts)
- [HTTP and router providers](app.config.ts)
- [Development proxy](proxy.conf.json)
- [Bootstrap entry point](main.ts)

## Screenshot

![Student profile loaded through a dynamic route](screenshots/dynamic-student-route.png)

Run the app and the Day-13 student service together. The proxy maps `/api/students` to the backend on port 8081.
