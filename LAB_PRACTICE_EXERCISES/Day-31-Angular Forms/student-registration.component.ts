import { Component, inject } from '@angular/core';
import { FormsModule, NgForm, ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

interface StudentInput {
  firstName: string;
  lastName: string;
  email: string;
}

@Component({
  selector: 'app-student-registration',
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule],
  template: `
    <main class="registration">
      <h1>Student registration</h1>
      <div class="forms">
        <form #templateForm="ngForm" (ngSubmit)="submitTemplate(templateForm)" novalidate>
          <h2>Template-driven</h2>
          <label>First name
            <input [(ngModel)]="templateDraft.firstName" name="firstName" required minlength="2" pattern="[A-Za-z][A-Za-z '\\-]*" #templateFirst="ngModel" />
          </label>
          @if (templateFirst.invalid && (templateFirst.touched || templateForm.submitted)) {
            <small role="alert">Enter at least two letters.</small>
          }
          <label>Last name <input [(ngModel)]="templateDraft.lastName" name="lastName" required minlength="2" pattern="[A-Za-z][A-Za-z '\\-]*" /></label>
          <label>Email <input [(ngModel)]="templateDraft.email" name="email" type="email" required email pattern="^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$" /></label>
          <label>GPA (0–4) <input [(ngModel)]="templateDraft.gpa" name="gpa" type="number" min="0" max="4" /></label>
          <small>GPA demonstrates min/max validation and is not sent to the backend.</small>
          <button type="submit" [disabled]="saving">Submit template form</button>
        </form>

        <form [formGroup]="form" (ngSubmit)="submitReactive()" novalidate>
          <h2>Reactive</h2>
          <label>First name <input formControlName="firstName" /></label>
          @if (invalid('firstName')) { <small role="alert">Required; use at least two letters.</small> }
          <label>Last name <input formControlName="lastName" /></label>
          @if (invalid('lastName')) { <small role="alert">Required; use at least two letters.</small> }
          <label>Email <input formControlName="email" type="email" /></label>
          @if (invalid('email')) { <small role="alert">Enter a valid email address.</small> }
          <label>GPA (0–4) <input formControlName="gpa" type="number" /></label>
          @if (invalid('gpa')) { <small role="alert">GPA must be between 0 and 4.</small> }
          <button type="submit" [disabled]="saving">Submit reactive form</button>
        </form>
      </div>
      @if (message) { <p class="success">{{ message }}</p> }
      @if (errorMessage) { <p class="error" role="alert">{{ errorMessage }}</p> }
    </main>
  `,
  styles: [`
    .registration { max-width: 64rem; margin: 2rem auto; color: #193e39; font: 1rem/1.5 system-ui, sans-serif; }
    .forms { display: grid; grid-template-columns: repeat(auto-fit, minmax(18rem, 1fr)); gap: 1.25rem; }
    form { display: grid; gap: .65rem; padding: 1.25rem; border: 1px solid #dce8e4; border-radius: .9rem; }
    label { display: grid; gap: .35rem; } input, button { padding: .65rem; border: 1px solid #becfc9; border-radius: .45rem; }
    small, .error { color: #ad3f36; } .success { color: #13745e; }
  `],
})
export class StudentRegistrationComponent {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  readonly form = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z][A-Za-z '\-]*$/)]],
    lastName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z][A-Za-z '\-]*$/)]],
    email: ['', [Validators.required, Validators.email, Validators.pattern(/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/)]],
    gpa: [3, [Validators.min(0), Validators.max(4)]],
  });
  templateDraft: StudentInput & { gpa: number } = { firstName: '', lastName: '', email: '', gpa: 3 };
  saving = false;
  message = '';
  errorMessage = '';
  private submitted = false;

  invalid(name: 'firstName' | 'lastName' | 'email' | 'gpa'): boolean {
    const control = this.form.controls[name];
    return control.invalid && (control.touched || this.submitted);
  }

  submitTemplate(form: NgForm): void {
    if (form.invalid) return;
    this.save(this.templateDraft);
  }

  submitReactive(): void {
    this.submitted = true;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { firstName, lastName, email } = this.form.getRawValue();
    this.save({ firstName, lastName, email });
  }

  private save(student: StudentInput): void {
    this.saving = true;
    this.errorMessage = '';
    this.http.post('/api/students', student).subscribe({
      next: () => {
        this.message = 'Student registered.';
        this.saving = false;
      },
      error: () => {
        this.errorMessage = 'Could not submit the form. Check the Spring Boot API and try again.';
        this.saving = false;
      },
    });
  }
}
