# Day 20: Context API and React Router

A Vite + React campus portal with Home, Students, Courses, and About pages, declarative client-side navigation, a shared authentication context, and a protected Student Dashboard route.

## Run the project

From `campus-portal`:

```powershell
npm.cmd install
npm.cmd run dev
```

Open the local address printed by Vite. Build with `npm.cmd run build`.

## Explore the exercises

- Use the top navigation to visit Home, Students, Courses, and About without a full page reload.
- Open **Student Dashboard** while signed out to see the protected route redirect to Sign in. After the demo sign-in, the app returns to the dashboard you requested.
- `AuthProvider` exposes `user`, `isAuthenticated`, `login`, and `logout` through `useAuth`.
- Sign in is a local classroom demonstration: any non-empty name, valid email, and password opens the dashboard. It does not connect to a server or verify a real account.
