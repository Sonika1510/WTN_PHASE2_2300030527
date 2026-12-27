# Day 23: TypeScript

This lesson covers TypeScript installation and basic language features, then models students with classes, interfaces, and inheritance.

## Setup and run

From this folder, install the project dependencies and run the compiled program:

```powershell
npm.cmd install
npm.cmd start
```

`npm start` compiles the TypeScript in `src` into `dist`, then runs the generated JavaScript with Node.js. To compile without running it, use `npm.cmd run build`.

## Exercises

- **1. Install TypeScript:** TypeScript is a project development dependency in `package.json`.
- **2. Fundamentals:** `src/basics.ts` demonstrates typed variables, primitive and union types, arrays, functions, loops, and conditional logic.
- **3. Student class:** `src/student.ts` defines properties, a constructor, and methods.
- **4. Inheritance:** `src/honors-student.ts` extends `Student` and overrides a method.
- **5. Interfaces:** `Student` implements `Identifiable` and `ContactDetails`.
- **6. Student array:** `src/index.ts` creates a typed array of student objects and displays each student's details.
