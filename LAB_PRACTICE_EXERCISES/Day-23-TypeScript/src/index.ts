import { runBasicsExamples } from "./basics";
import { HonorsStudent } from "./honors-student";
import { Student } from "./student";

runBasicsExamples();

console.log("\nExercises 3–6: Students, classes, inheritance, and interfaces");

const students: Student[] = [
  new Student(101, "Asha", "Rao", "asha.rao@example.com"),
  new HonorsStudent(
    102,
    "Dev",
    "Shah",
    "dev.shah@example.com",
    "Academic Excellence",
  ),
  new Student(103, "Mina", "Das", "mina.das@example.com"),
];

for (const student of students) {
  console.log(student.getDetails());
}
