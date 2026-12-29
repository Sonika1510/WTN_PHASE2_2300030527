import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ChildComponent } from '../../components/child/child';
import { Student } from '../../models/student';
import { StudentService } from '../../services/student.service';

@Component({
  selector: 'app-parent',
  standalone: true,
  imports: [ChildComponent, MatButtonModule, MatIconModule, RouterLink],
  template: `
    <section class="page-heading"><div><div class="eyebrow">Nested components · Input and Output</div><h1>Community board</h1><p>The parent sends a student array into the child. A selected card emits one student back up.</p></div><a mat-flat-button routerLink="/add-student"><mat-icon>person_add</mat-icon> Add student</a></section>
    @if (loading) { <div class="state">Loading student cards…</div> }
    @if (errorMessage) { <div class="state error">{{ errorMessage }}</div> }
    <section class="board-layout">
      <div class="board-main"><app-child [students]="students" (studentSelected)="selectStudent($event)" /></div>
      <aside class="selected-panel">
        <div class="eyebrow">Parent state</div><h2>Selected student</h2>
        @if (selectedStudent; as selected) {
          <div class="selected-person"><span class="selected-avatar">{{ selected.firstName.slice(0, 1) }}</span><strong>{{ selected.firstName }} {{ selected.lastName }}</strong><small>{{ selected.email }}</small><a [routerLink]="['/students', selected.id]">Open profile <mat-icon>arrow_forward</mat-icon></a></div>
        } @else { <p class="empty-copy">Select a student card. The child component will emit the selected student to this parent.</p> }
      </aside>
    </section>
  `,
  styleUrl: './parent.scss',
})
export class ParentComponent implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  students: Student[] = [];
  selectedStudent: Student | null = null;
  loading = true;
  errorMessage = '';

  ngOnInit(): void {
    this.studentService.getStudents().subscribe({
      next: (students) => {
        this.students = students;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.errorMessage = 'Could not load the student cards from the API.';
        this.loading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  selectStudent(student: Student): void {
    this.selectedStudent = student;
  }
}
