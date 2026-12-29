import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { StudentInput } from './student.model';
import { StudentService } from './student.service';

@Component({
  selector: 'app-student-registration-page',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <main>
      <a routerLink="/students">← Back to students</a>
      <h1>Add student</h1>
      <form #form="ngForm" (ngSubmit)="submit()" novalidate>
        <label>First name <input [(ngModel)]="draft.firstName" name="firstName" required /></label>
        <label>Last name <input [(ngModel)]="draft.lastName" name="lastName" required /></label>
        <label>Email <input [(ngModel)]="draft.email" name="email" type="email" required email /></label>
        <button type="submit" [disabled]="form.invalid || saving">Save student</button>
      </form>
      @if (message) { <p>{{ message }}</p> }
      @if (errorMessage) { <p role="alert">{{ errorMessage }}</p> }
    </main>
  `,
  styles: [`main { display: grid; gap: .8rem; max-width: 32rem; margin: 2rem auto; font: 1rem/1.5 system-ui, sans-serif; } form, label { display: grid; gap: .5rem; } input, button { padding: .65rem; }`],
})
export class StudentRegistrationPageComponent {
  private readonly service = inject(StudentService);
  draft: StudentInput = { firstName: '', lastName: '', email: '' };
  saving = false;
  message = '';
  errorMessage = '';

  submit(): void {
    this.saving = true;
    this.errorMessage = '';
    this.service.addStudent(this.draft).subscribe({
      next: () => {
        this.message = 'Student registered.';
        this.saving = false;
      },
      error: () => {
        this.errorMessage = 'Could not save this student. Check the API and try again.';
        this.saving = false;
      },
    });
  }
}
