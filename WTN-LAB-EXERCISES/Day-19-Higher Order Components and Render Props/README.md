# Day 19: Higher Order Components and Render Props

A Vite + React playground comparing normal components, a Higher Order Component, and the render props pattern.

## Run the project

From `component-patterns`:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the local address printed by Vite. Build with `npm.cmd run build`.

## Exercises

1. `withLogger` is a Higher Order Component that adds render metadata and console logging.
2. `withLogger(StudentList)` and `withLogger(CourseList)` both show their render counts. Try searching either list to see its wrapped component update.
3. `RenderCounter` uses a function child to expose count state and actions; the parent supplies the UI.
4. The comparison cards summarize normal components, HOCs, and render props and suggest when each pattern fits.
