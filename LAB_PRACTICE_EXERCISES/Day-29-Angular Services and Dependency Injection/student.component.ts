import { Component, inject } from '@angular/core';
import { StudentService } from './student.service';

@Component({
  selector: 'app-student-service-demo',
  standalone: true,
  template: `
    <main class="service-demo">
      <h1>Student service · dependency injection</h1>
      <button type="button" (click)="addStudent()">Add sample student</button>
      <ul>
        @for (student of students; track student.id) {
          <li>
            <span>{{ student.firstName }} {{ student.lastName }} · {{ student.email }}</span>
            <button type="button" (click)="renameStudent(student.id)">Update</button>
            <button type="button" (click)="removeStudent(student.id)">Delete</button>
          </li>
        } @empty {
          <li>No students</li>
        }
      </ul>
    </main>
  `,
  styles: [`.service-demo { max-width: 50rem; margin: 2rem auto; color: #173d38; font: 1rem/1.5 system-ui, sans-serif; } li { display: flex; justify-content: space-between; gap: 1rem; margin: .5rem 0; padding: .75rem; background: #f3f8f6; border-radius: .6rem; } button { padding: .45rem .7rem; }`],
})
export class StudentServiceDemoComponent {
  private readonly studentService = inject(StudentService);
  students = this.studentService.getStudents();

  addStudent(): void {
    this.studentService.addStudent({
      firstName: 'Nina',
      lastName: 'Patel',
      email: `nina${Date.now()}@example.edu`,
    });
    this.refresh();
  }

  renameStudent(id: number): void {
    const student = this.studentService.getStudentById(id);
    if (!student) return;
    this.studentService.updateStudent(id, { ...student, lastName: `${student.lastName} Jr.` });
    this.refresh();
  }

  removeStudent(id: number): void {
    this.studentService.deleteStudent(id);
    this.refresh();
  }

  private refresh(): void {
    this.students = this.studentService.getStudents();
  }
}
