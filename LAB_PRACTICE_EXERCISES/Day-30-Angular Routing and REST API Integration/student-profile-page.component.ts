import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Student } from './student.model';
import { StudentService } from './student.service';

@Component({
  selector: 'app-student-profile-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main>
      <a routerLink="/students">← Back to students</a>
      @if (loading) { <p>Loading profile…</p> }
      @else if (errorMessage) { <p role="alert">{{ errorMessage }}</p> }
      @else if (student) {
        <h1>{{ student.firstName }} {{ student.lastName }}</h1>
        <p>{{ student.email }}</p>
      }
    </main>
  `,
  styles: [`main { max-width: 42rem; margin: 2rem auto; font: 1rem/1.6 system-ui, sans-serif; }`],
})
export class StudentProfilePageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly studentService = inject(StudentService);
  student: Student | null = null;
  loading = true;
  errorMessage = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id < 1) {
      this.errorMessage = 'The student ID is invalid.';
      this.loading = false;
      return;
    }
    this.studentService.getStudentById(id).subscribe({
      next: (student) => {
        this.student = student;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Could not load this student profile.';
        this.loading = false;
      },
    });
  }
}
