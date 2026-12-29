import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm, ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Student, StudentInput } from '../../models/student';
import { StudentService } from '../../services/student.service';

@Component({
  selector: 'app-student-form',
  standalone: true,
  imports: [FormsModule, MatButtonModule, MatFormFieldModule, MatIconModule, MatInputModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="page-heading">
      <div><div class="eyebrow">Student records · Registration</div><h1>{{ editingId ? 'Update student' : 'Register a student' }}</h1><p>Choose either form style. Both send the same student DTO to Spring Boot.</p></div>
      <a mat-button routerLink="/students"><mat-icon>arrow_back</mat-icon> Directory</a>
    </section>

    <div class="mode-switch" role="group" aria-label="Form style">
      <button type="button" [class.selected]="formMode === 'template'" (click)="formMode = 'template'">Template-driven</button>
      <button type="button" [class.selected]="formMode === 'reactive'" (click)="formMode = 'reactive'">Reactive form</button>
    </div>

    <section class="form-layout">
      <article class="form-panel">
        @if (formMode === 'template') {
          <form #studentForm="ngForm" (ngSubmit)="submitTemplate(studentForm)" novalidate>
            <div class="form-intro"><span class="form-icon"><mat-icon>assignment_ind</mat-icon></span><div><h2>Template-driven form</h2><p>Uses ngModel and validation attributes in the template.</p></div></div>
            <mat-form-field appearance="outline"><mat-label>First name</mat-label><input matInput [(ngModel)]="templateDraft.firstName" name="firstName" #templateFirst="ngModel" required minlength="2" pattern="[A-Za-z][A-Za-z '\\-]*"><mat-icon matSuffix>badge</mat-icon>@if (templateFirst.invalid && (templateFirst.touched || studentForm.submitted)) { <mat-error>Use at least two letters.</mat-error> }</mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Last name</mat-label><input matInput [(ngModel)]="templateDraft.lastName" name="lastName" #templateLast="ngModel" required minlength="2" pattern="[A-Za-z][A-Za-z '\\-]*">@if (templateLast.invalid && (templateLast.touched || studentForm.submitted)) { <mat-error>Use at least two letters.</mat-error> }</mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Email</mat-label><input matInput type="email" [(ngModel)]="templateDraft.email" name="email" #templateEmail="ngModel" required email pattern="^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"><mat-icon matSuffix>mail</mat-icon>@if (templateEmail.invalid && (templateEmail.touched || studentForm.submitted)) { <mat-error>Enter a valid email address.</mat-error> }</mat-form-field>
            <mat-form-field appearance="outline"><mat-label>GPA (0–4, practice field)</mat-label><input matInput type="number" [(ngModel)]="templateDraft.gpa" name="gpa" #templateGpa="ngModel" min="0" max="4"><mat-hint>GPA demonstrates min/max validation; it is not stored by the Day-13 API.</mat-hint>@if (templateGpa.invalid) { <mat-error>GPA must be between 0 and 4.</mat-error> }</mat-form-field>
            <div class="form-actions"><button mat-flat-button type="submit" [disabled]="saving"><mat-icon>{{ editingId ? 'save' : 'person_add' }}</mat-icon>{{ saving ? 'Saving…' : editingId ? 'Save changes' : 'Create student' }}</button><a mat-button routerLink="/students">Cancel</a></div>
          </form>
        } @else {
          <form [formGroup]="reactiveForm" (ngSubmit)="submitReactive()" novalidate>
            <div class="form-intro"><span class="form-icon"><mat-icon>rule</mat-icon></span><div><h2>Reactive form</h2><p>Uses a FormGroup and explicit validators in TypeScript.</p></div></div>
            <mat-form-field appearance="outline"><mat-label>First name</mat-label><input matInput formControlName="firstName"><mat-icon matSuffix>badge</mat-icon>@if (controlInvalid('firstName')) { <mat-error>First name is required and needs at least two letters.</mat-error> }</mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Last name</mat-label><input matInput formControlName="lastName">@if (controlInvalid('lastName')) { <mat-error>Last name is required and needs at least two letters.</mat-error> }</mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Email</mat-label><input matInput type="email" formControlName="email"><mat-icon matSuffix>mail</mat-icon>@if (controlInvalid('email')) { <mat-error>Enter an email that matches name&#64;domain.com.</mat-error> }</mat-form-field>
            <mat-form-field appearance="outline"><mat-label>GPA (0–4, practice field)</mat-label><input matInput type="number" formControlName="gpa"><mat-hint>GPA demonstrates min/max validation; it is not stored by the Day-13 API.</mat-hint>@if (controlInvalid('gpa')) { <mat-error>GPA must be between 0 and 4.</mat-error> }</mat-form-field>
            <div class="form-actions"><button mat-flat-button type="submit" [disabled]="saving"><mat-icon>{{ editingId ? 'save' : 'person_add' }}</mat-icon>{{ saving ? 'Saving…' : editingId ? 'Save changes' : 'Create student' }}</button><a mat-button routerLink="/students">Cancel</a></div>
          </form>
        }
        @if (message) { <div class="success-message"><mat-icon>check_circle</mat-icon>{{ message }}</div> }
        @if (errorMessage) { <div class="error-message"><mat-icon>error_outline</mat-icon>{{ errorMessage }}</div> }
      </article>

      <aside class="form-aside">
        <div class="aside-icon"><mat-icon>shield</mat-icon></div><h2>Validation checklist</h2>
        <ul><li>Required first and last name</li><li>Minimum two characters</li><li>Email format and pattern</li><li>GPA range from 0 to 4</li></ul>
        <div class="api-note"><mat-icon>info</mat-icon><p>The backend student DTO accepts first name, last name, and email. GPA stays in the browser as a validation exercise.</p></div>
      </aside>
    </section>
  `,
  styleUrl: './student-form.scss',
})
export class StudentFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly studentService = inject(StudentService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  readonly reactiveForm = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z][A-Za-z '\\-]*$/)]],
    lastName: ['', [Validators.required, Validators.minLength(2), Validators.pattern(/^[A-Za-z][A-Za-z '\\-]*$/)]],
    email: ['', [Validators.required, Validators.email, Validators.pattern(/^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/)]],
    gpa: [3, [Validators.min(0), Validators.max(4)]],
  });
  templateDraft = { firstName: '', lastName: '', email: '', gpa: 3 };
  formMode: 'template' | 'reactive' = 'reactive';
  editingId: number | null = null;
  saving = false;
  message = '';
  errorMessage = '';

  ngOnInit(): void {
    const id = Number(this.route.snapshot.queryParamMap.get('id'));
    if (!Number.isInteger(id) || id <= 0) return;
    this.editingId = id;
    this.studentService.getStudentById(id).subscribe({
      next: (student) => {
        this.fillForms(student);
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.errorMessage = 'Could not load this student for editing.';
        this.changeDetector.markForCheck();
      },
    });
  }

  controlInvalid(name: 'firstName' | 'lastName' | 'email' | 'gpa'): boolean {
    const control = this.reactiveForm.controls[name];
    return control.invalid && (control.touched || this.reactiveFormSubmitted);
  }

  private reactiveFormSubmitted = false;

  submitTemplate(form: NgForm): void {
    if (form.invalid) return;
    this.saveStudent({ firstName: this.templateDraft.firstName.trim(), lastName: this.templateDraft.lastName.trim(), email: this.templateDraft.email.trim() });
  }

  submitReactive(): void {
    this.reactiveFormSubmitted = true;
    if (this.reactiveForm.invalid) {
      this.reactiveForm.markAllAsTouched();
      return;
    }
    const { firstName, lastName, email } = this.reactiveForm.getRawValue();
    this.saveStudent({ firstName: firstName.trim(), lastName: lastName.trim(), email: email.trim() });
  }

  private fillForms(student: Student): void {
    const values = { firstName: student.firstName, lastName: student.lastName, email: student.email };
    this.templateDraft = { ...values, gpa: 3 };
    this.reactiveForm.patchValue({ ...values, gpa: 3 });
  }

  private saveStudent(student: StudentInput): void {
    this.saving = true;
    this.errorMessage = '';
    const request = this.editingId
      ? this.studentService.updateStudent(this.editingId, student)
      : this.studentService.addStudent(student);
    request.subscribe({
      next: () => {
        this.saving = false;
        this.message = this.editingId ? 'Student details updated.' : 'Student registered.';
        this.changeDetector.markForCheck();
        void this.router.navigate(['/students']);
      },
      error: (error: { error?: { message?: string; error?: string } }) => {
        this.saving = false;
        this.errorMessage = error.error?.message || error.error?.error || 'Could not save the student. Check the backend and try again.';
        this.changeDetector.markForCheck();
      },
    });
  }
}
