import { Injectable } from '@angular/core';
import { Student, StudentInput } from './student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private nextId = 104;
  private students: Student[] = [
    { id: 101, firstName: 'Aarav', lastName: 'Mehta', email: 'aarav@example.edu' },
    { id: 102, firstName: 'Mira', lastName: 'Shah', email: 'mira@example.edu' },
    { id: 103, firstName: 'Kabir', lastName: 'Rao', email: 'kabir@example.edu' },
  ];

  getStudents(): Student[] {
    return this.students.map((student) => ({ ...student }));
  }

  getStudentById(id: number): Student | undefined {
    const student = this.students.find((candidate) => candidate.id === id);
    return student ? { ...student } : undefined;
  }

  addStudent(input: StudentInput): Student {
    const student = { id: this.nextId++, ...input };
    this.students = [...this.students, student];
    return { ...student };
  }

  updateStudent(id: number, input: StudentInput): Student | undefined {
    const index = this.students.findIndex((student) => student.id === id);
    if (index < 0) return undefined;
    this.students = this.students.map((student) => student.id === id ? { id, ...input } : student);
    return this.getStudentById(id);
  }

  deleteStudent(id: number): boolean {
    const before = this.students.length;
    this.students = this.students.filter((student) => student.id !== id);
    return this.students.length < before;
  }
}
