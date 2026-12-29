# Day 31: Angular Forms

This day contains a standalone template-driven and reactive registration component; the integrated app also demonstrates both forms in [Day 24](../Day-24-angular/student-angular-app/).

## Exercises

- Student registration with template-driven forms and `ngModel`.
- Reactive forms with `FormBuilder` and typed controls.
- Required, minimum length, email, pattern, minimum, and maximum validation.
- Contextual validation messages and submission to the Spring Boot API.

## Source map

- [Registration form component](student-registration.component.ts)
- [Bootstrap entry point](main.ts)
- [Integrated form implementation](../Day-24-angular/student-angular-app/src/app/pages/students/student-form.ts)

## Screenshot

![Student registration form and validation](screenshots/student-registration.png)

Both form modes submit the backend's first-name, last-name, and email DTO; GPA is a browser-only min/max validation exercise.
