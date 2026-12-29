# Day 24: Angular

This day introduces Angular CLI and builds a student-management learning app with Angular Material, routing, forms, component communication, lifecycle hooks, and a Spring Boot REST API client.

Open [student-angular-app](student-angular-app/) for the runnable app and its exercise map.

## Quick start

Node.js 22.19 is installed. From `student-angular-app`, install packages and run the Angular dev server:

```powershell
npm.cmd install
npm.cmd start
```

The Angular CLI and Material packages are local dependencies. To install the CLI globally for other projects, run `npm install -g @angular/cli@21` with the current Node.js version. Angular 21 supports Node 22.12+, while Angular 22 requires Node 22.22.3 or newer according to Angular’s [version compatibility guide](https://angular.dev/reference/versions).

## App structure

- `src/`: application source, entry point, global styles, and the `assets/` directory.
- `src/app/`: root component, routes, reusable components, pages, models, and service.
- `angular.json`: Angular CLI build, serve, and asset configuration.
- `package.json`: scripts and Angular dependencies.
- `src/main.ts`: bootstraps the standalone Angular application.

The app covers the requested exercises. Its StudentService calls `/api/students` through `proxy.conf.json` to the Day-13 student service at port 8081. It uses the backend’s existing DTO (first name, last name, email); department and GPA are UI-only learning fields.
