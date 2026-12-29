import { Component } from '@angular/core';
import { Student } from './student.model';
import { StudentChildComponent } from './student-child.component';

@Component({
  selector: 'app-student-parent',
  standalone: true,
  imports: [StudentChildComponent],
  template: `
    <main class="board">
      <h1>Student community</h1>
      <p>Parent passes the student list down. The child emits a selected student back up.</p>
      <app-student-child [students]="students" (studentSelected)="selectStudent($event)" />
      <aside class="selection">
        @if (selectedStudent; as student) {
          Selected in parent: <strong>{{ student.name }}</strong> · {{ student.department }}
        } @else {
          Select a card to update parent state.
        }
      </aside>
    </main>
  `,
  styles: [`
    .board { max-width: 52rem; margin: 2rem auto; color: #183e39; font: 1rem/1.5 system-ui, sans-serif; }
    .selection { margin-top: 1rem; padding: 1rem; background: #eff7f4; border-radius: .7rem; }
  `],
})
export class StudentParentComponent {
  readonly students: Student[] = [
    { id: 101, name: 'Aarav Mehta', department: 'Computer Science', email: 'aarav@example.edu' },
    { id: 102, name: 'Mira Shah', department: 'Design', email: 'mira@example.edu' },
    { id: 103, name: 'Kabir Rao', department: 'Mathematics', email: 'kabir@example.edu' },
  ];
  selectedStudent: Student | null = null;

  selectStudent(student: Student): void {
    this.selectedStudent = student;
  }
}
