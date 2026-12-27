# Day 14: Introduction to React and Project Setup

This exercise introduces a React application created with Vite. Create React App appears in older course material, but it is deprecated for new applications; this practical uses Vite.

## Requirements

- Node.js (includes npm). Check with `node --version` and `npm --version`.
- From PowerShell on Windows, use `npm.cmd` if the `npm` PowerShell script is blocked by the local execution policy.

## Run the application

Open a terminal in `student-react-app` and run:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the local URL printed by Vite, usually `http://localhost:5173`. Stop the server with Ctrl+C. To make a production build, run `npm.cmd run build`.

The equivalent scaffold command for a fresh project is:

```powershell
npm.cmd create vite@latest student-react-app -- --template react
cd student-react-app
npm.cmd install
npm.cmd run dev
```

## Project structure

| Path | Purpose |
|---|---|
| `package.json` | Project metadata, dependencies, and commands such as `dev` and `build`. `npm install` resolves the declared packages and creates `package-lock.json`. |
| `src/` | Application source code. React components and styles live here. |
| `public/` | Static files served from the site root without being imported by JavaScript. |
| `src/App.jsx` | The root application component; it supplies student data to `Welcome`. |
| `src/main.jsx` | Browser entry point; it mounts `App` into the `root` element in `index.html`. |

## Exercise 4: Welcome component

`src/components/Welcome.jsx` is a reusable function component. It receives a `student` object through props and displays a name, course, institution, and year. Edit the `student` object in `src/App.jsx` to personalize the profile.
