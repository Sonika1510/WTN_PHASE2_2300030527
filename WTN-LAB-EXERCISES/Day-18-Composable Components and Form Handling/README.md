# Day 18: Composable Components and Form Handling

A Vite + React student registration app demonstrating reusable fields, controlled and uncontrolled forms, validation, and a submitted student summary.

## Run the project

From `student-registration`:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the local address printed by Vite. Build with `npm.cmd run build`.

## Exercises

- Register a student with name, roll number, email, department, and gender.
- Switch between controlled inputs (React state owns each value) and uncontrolled inputs (`FormData` reads values from the form DOM on submit).
- Required values are checked before submission. Email must have a valid address shape. Roll numbers must be 3–20 characters, start with a letter or number, and may also contain hyphens or slashes.
- A successful submission appears in the registration summary.
- `FormField` is composed around each input to keep labels, hints, and validation feedback consistent.
