# Day 25: Angular Components and Data Binding

This day contains a bootstrappable standalone Angular component and entry point. It also maps to the integrated examples in [student-angular-app](../Day-24-angular/student-angular-app/).

## Exercises

- Standalone student, profile, and reusable card components.
- Interpolation, property binding, click/input event binding, and two-way `ngModel` binding.
- Student profile page with router-provided student ID and data loaded through the service.

## Source map

- [Student component](student.component.ts)
- [Bootstrap entry point](main.ts)
- [Integrated profile component](../Day-24-angular/student-angular-app/src/app/pages/students/student-profile.ts)

## Screenshot

![Student profile and component binding example](screenshots/student-profile.png)

The standalone example demonstrates interpolation, property/event binding, and `ngModel`. For the integrated profile route, run `npm.cmd start` from `student-angular-app` and open `/students/:id`.
