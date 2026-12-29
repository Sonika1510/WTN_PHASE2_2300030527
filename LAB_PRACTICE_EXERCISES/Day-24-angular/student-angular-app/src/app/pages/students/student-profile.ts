import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Student } from '../../models/student';
import { StudentService } from '../../services/student.service';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, RouterLink],
  template: `
    <a class="back-link" routerLink="/students"><mat-icon>arrow_back</mat-icon> Back to directory</a>
    @if (loading) {
      <section class="profile-state"><mat-icon>hourglass_top</mat-icon><h1>Loading profile…</h1></section>
    } @else if (errorMessage) {
      <section class="profile-state error"><mat-icon>cloud_off</mat-icon><h1>Profile unavailable</h1><p>{{ errorMessage }}</p></section>
    } @else if (student) {
      <section class="profile-card">
        <div class="profile-banner"></div>
        <div class="profile-body">
          <div class="avatar">{{ student.firstName.slice(0, 1) }}{{ student.lastName.slice(0, 1) }}</div>
          <div class="profile-title"><div class="eyebrow">Student profile · #{{ student.id }}</div><h1>{{ student.firstName }} {{ student.lastName }}</h1><p>Student record from the Spring Boot REST API</p></div>
          <a mat-flat-button [routerLink]="['/add-student']" [queryParams]="{ id: student.id }"><mat-icon>edit</mat-icon> Edit profile</a>
          <div class="profile-details">
            <div><span>Email address</span><strong>{{ student.email }}</strong></div>
            <div><span>Department</span><strong>{{ student.department || 'Not supplied by the current API' }}</strong></div>
            <div><span>Record ID</span><strong>{{ student.id }}</strong></div>
          </div>
        </div>
      </section>
    }
  `,
  styleUrl: './student-profile.scss',
})
export class StudentProfileComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly studentService = inject(StudentService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  student: Student | null = null;
  loading = true;
  errorMessage = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) {
      this.loading = false;
      this.errorMessage = 'The student ID is invalid.';
      return;
    }
    this.studentService.getStudentById(id).subscribe({
      next: (student) => {
        this.student = student;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.errorMessage = 'The student could not be found or the API is unavailable.';
        this.loading = false;
        this.changeDetector.markForCheck();
      },
    });
  }
}
