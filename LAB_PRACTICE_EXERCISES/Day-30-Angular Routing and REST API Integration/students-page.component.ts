import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Student } from './student.model';
import { StudentService } from './student.service';

@Component({
  selector: 'app-students-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main>
      <h1>Students</h1>
      @if (loading) {
        <p>Loading students…</p>
      } @else if (errorMessage) {
        <p role="alert">{{ errorMessage }}</p>
        <button type="button" (click)="loadStudents()">Retry</button>
      } @else {
        <a routerLink="/add-student">Add student</a>
        <ul>
          @for (student of students; track student.id) {
            <li><a [routerLink]="['/students', student.id]">{{ student.firstName }} {{ student.lastName }}</a> · {{ student.email }}</li>
          } @empty {
            <li>No students have been registered.</li>
          }
        </ul>
      }
    </main>
  `,
  styles: [`main { max-width: 48rem; margin: 2rem auto; font: 1rem/1.6 system-ui, sans-serif; } li { margin: .6rem 0; }`],
})
export class StudentsPageComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  students: Student[] = [];
  loading = true;
  errorMessage = '';

  ngOnInit(): void {
    this.loadStudents();
  }

  loadStudents(): void {
    this.loading = true;
    this.errorMessage = '';
    this.studentService.getStudents().subscribe({
      next: (students) => {
        this.students = students;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Could not load students. Check the Spring Boot API and retry.';
        this.loading = false;
      },
    });
  }
}
