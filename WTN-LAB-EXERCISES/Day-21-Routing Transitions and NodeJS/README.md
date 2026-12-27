# Day 14: Routing Transitions and NodeJS

A standalone React Router and Node.js workshop. It is separate from the existing Day 14 React setup folder.

## Start the React app

In one terminal, change to `routing-node-workshop/client` and run:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the Vite URL. The app demonstrates Home, Students, Courses, Node.js, and About navigation. Students is a nested route with an index directory and a dynamic `:studentId` detail route.

## Start the Node.js server

In another terminal, change to `routing-node-workshop/node-server` and run:

```powershell
npm.cmd start
```

The server uses Node's built-in `http` module on port 3001 and reads `students.json` with the file system module. Try these endpoints in a browser:

- `http://localhost:3001/api/health`
- `http://localhost:3001/api/students`
- `http://localhost:3001/api/students/ST-2418`
- `http://localhost:3001/api/students/export` (streams the JSON file)

## Node concepts demo

From the `node-server` folder, run `npm.cmd run concepts`. It demonstrates built-in modules, npm scripts, a UTF-8 Buffer, file metadata, and a readable file stream.

## Project map

- `client/src/App.jsx` defines React Router routes.
- `client/src/components/StudentDirectoryLayout.jsx` is the parent route layout with an `Outlet` for nested student routes.
- `client/src/pages/StudentDetailPage.jsx` reads `:studentId` with `useParams`.
- `node-server/server.js` handles HTTP requests and returns student JSON.
- `node-server/students.json` is the local data file.
- `node-server/concepts.js` gives small demonstrations of modules, npm, buffers, streams, and the file system.
