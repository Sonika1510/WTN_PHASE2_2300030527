import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { LifecycleDemoComponent } from '../../components/lifecycle-demo/lifecycle-demo';
import { Student } from '../../models/student';
import { StudentService } from '../../services/student.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, DecimalPipe, FormsModule, LifecycleDemoComponent, MatButtonModule, MatIconModule, RouterLink],
  template: `
    <section class="welcome-row">
      <div>
        <div class="eyebrow">Student administration · {{ today | date: 'fullDate' }}</div>
        <h1>Make room for <span>what’s next.</span></h1>
        <p class="lead">A small workspace to learn Angular by managing student records from the REST API.</p>
        <div class="actions">
          <a mat-flat-button routerLink="/students"><mat-icon>groups</mat-icon> Browse students</a>
          <a mat-stroked-button routerLink="/add-student">Register a student</a>
        </div>
      </div>
      <div class="hero-card">
        <div class="hero-icon"><mat-icon>auto_awesome</mat-icon></div>
        <div class="hero-overline">Today’s focus</div>
        <h2>Learn by building</h2>
        <p>Components, templates, services, routing, forms, and UI patterns in one app.</p>
      </div>
    </section>

    <section class="metric-grid" aria-label="Learning project metrics">
      <article class="metric-card"><span class="metric-icon mint"><mat-icon>groups</mat-icon></span><div><span class="metric-label">Students in API</span><strong>{{ students.length | number: '1.0-0' }}</strong></div></article>
      <article class="metric-card"><span class="metric-icon sand"><mat-icon>account_balance_wallet</mat-icon></span><div><span class="metric-label">Sample fee</span><strong>{{ sampleFee | currency: 'INR': 'symbol': '1.0-0' }}</strong></div></article>
      <article class="metric-card"><span class="metric-icon lilac"><mat-icon>code</mat-icon></span><div><span class="metric-label">Framework</span><strong>Angular {{ angularMajor }}</strong></div></article>
    </section>

    <section class="content-grid">
      <article class="panel learning-panel">
        <div class="section-heading"><div><div class="eyebrow">Project map</div><h2>Explore the workspace</h2></div><a routerLink="/community">Component demo <mat-icon>arrow_forward</mat-icon></a></div>
        <div class="learning-list">
          <a routerLink="/students"><span class="step-no">01</span><span><b>Student directory</b><small>Material table, sorting, paging, and department filter</small></span><mat-icon>chevron_right</mat-icon></a>
          <a routerLink="/add-student"><span class="step-no">02</span><span><b>Registration forms</b><small>Template-driven and reactive validation</small></span><mat-icon>chevron_right</mat-icon></a>
          <a routerLink="/community"><span class="step-no">03</span><span><b>Component communication</b><small>Inputs, outputs, and reusable student cards</small></span><mat-icon>chevron_right</mat-icon></a>
        </div>
      </article>

      <article class="panel lifecycle-panel">
        <div class="section-heading"><div><div class="eyebrow">Component lifecycle</div><h2>Watch Angular work</h2></div><mat-icon class="quiet-icon">cycle</mat-icon></div>
        <label class="field-label" for="lifecycle-student">Change the input student</label>
        <select id="lifecycle-student" [ngModel]="selectedStudent?.id ?? ''" (ngModelChange)="selectStudent($event)">
          <option value="">No student selected</option>
          @for (student of students; track student.id) {
            <option [value]="student.id">{{ student.firstName }} {{ student.lastName }}</option>
          }
        </select>
        <app-lifecycle-demo [student]="selectedStudent">
          <span>Projected content lets you observe content lifecycle hooks.</span>
        </app-lifecycle-demo>
        @if (loading) { <p class="subtle">Loading the student input options…</p> }
        @if (errorMessage) { <p class="error-note">{{ errorMessage }}</p> }
      </article>
    </section>
  `,
  styleUrl: './home.scss',
})
export class HomeComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  readonly today = new Date();
  readonly sampleFee = 18750;
  readonly angularMajor = 21;
  students: Student[] = [];
  selectedStudent: Student | null = null;
  loading = true;
  errorMessage = '';

  ngOnInit(): void {
    this.studentService.getStudents().subscribe({
      next: (students) => {
        this.students = students;
        this.selectedStudent = students[0] ?? null;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'The student API is unavailable. Start the Spring Boot student-service to load records.';
        this.changeDetector.markForCheck();
      },
    });
  }

  selectStudent(id: string | number): void {
    this.selectedStudent = this.students.find((student) => student.id === Number(id)) ?? null;
  }
}
