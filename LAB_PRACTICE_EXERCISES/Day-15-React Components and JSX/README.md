# Day 15: React Components and JSX

This Vite + React exercise demonstrates JSX, reusable components, props, and component composition in a five-student directory.

## Run the app

From the `student-directory` folder:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the local address printed by Vite. Build the app with `npm.cmd run build`.

## Component map

- `Header` and `Footer` frame the page.
- `App.jsx` composes the page and provides the student data.
- `StudentDetails` presents a spotlight profile.
- `StudentList` maps over all five records and renders a `StudentCard` for each one.
- `StudentCard` is reusable: the same component appears in the spotlight and in the directory list.
- `src/data/students.js` contains the five example records.
