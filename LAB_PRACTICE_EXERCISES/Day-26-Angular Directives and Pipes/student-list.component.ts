import { CommonModule, CurrencyPipe, DatePipe, DecimalPipe, LowerCasePipe, UpperCasePipe } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Student {
  id: number;
  name: string;
  email: string;
  department: string;
  score: number;
  fee: number;
}

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, DatePipe, DecimalPipe, FormsModule, LowerCasePipe, UpperCasePipe],
  template: `
    <main class="directory">
      <p class="eyebrow">Directive and pipe practice · {{ today | date: 'longDate' }}</p>
      <h1>Student directory</h1>
      <label>
        Department
        <select [(ngModel)]="department" name="department">
          <option value="All">All departments</option>
          @for (option of departments; track option) {
            <option [value]="option">{{ option }}</option>
          }
        </select>
      </label>

      @switch (department) {
        @case ('All') { <p class="hint">Showing every department.</p> }
        @default { <p class="hint">Filtered to {{ department }}.</p> }
      }

      @if (filteredStudents.length > 0) {
        <section class="cards">
          @for (student of filteredStudents; track student.id) {
            <article class="card" [ngClass]="{ honors: student.score >= 90 }"
              [ngStyle]="{ 'border-left-color': student.score >= 90 ? '#168574' : '#c7d9d3' }">
              <h2>{{ student.name | uppercase }}</h2>
              <p>{{ student.email | lowercase }}</p>
              <p>{{ student.department }} · score {{ student.score | number: '1.1-1' }}</p>
              <p>Fee: {{ student.fee | currency: 'INR' }}</p>
              <span>{{ student.score >= 90 ? 'Honors' : 'Enrolled' }}</span>
            </article>
          } @empty {
            <p>No students match this department.</p>
          }
        </section>
      } @else {
        <p>No student records are available.</p>
      }

      <section class="legacy">
        <h2>Legacy structural directives</h2>
        <ng-container *ngIf="students.length; else emptyList">
          <span *ngFor="let student of students | slice: 0 : 2">{{ student.name }} </span>
        </ng-container>
        <ng-template #emptyList>Waiting for students</ng-template>
        <div [ngSwitch]="students.length > 0">
          <span *ngSwitchCase="true">*ngSwitchCase: students are loaded</span>
          <span *ngSwitchDefault>*ngSwitchDefault: no records</span>
        </div>
      </section>
    </main>
  `,
  styles: [`
    .directory { max-width: 55rem; margin: 2rem auto; color: #183e39; font: 1rem/1.5 system-ui, sans-serif; }
    .eyebrow, .hint { color: #187d70; }
    label { display: grid; max-width: 18rem; gap: .4rem; }
    select { padding: .6rem; border: 1px solid #bfd1cc; border-radius: .5rem; }
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(15rem, 1fr)); gap: 1rem; margin-top: 1rem; }
    .card { padding: 1rem; border: 1px solid #e1ebe8; border-left: 4px solid; border-radius: .8rem; }
    .honors { background: #eff8f5; }
    .legacy { margin-top: 1.5rem; padding: 1rem; background: #f5f8f7; border-radius: .8rem; }
  `],
})
export class StudentListComponent {
  readonly today = new Date();
  readonly departments = ['Computer Science', 'Design', 'Mathematics'];
  readonly students: Student[] = [
    { id: 101, name: 'Aarav Mehta', email: 'aarav@example.edu', department: 'Computer Science', score: 94.2, fee: 18750 },
    { id: 102, name: 'Mira Shah', email: 'mira@example.edu', department: 'Design', score: 88.5, fee: 16500 },
    { id: 103, name: 'Kabir Rao', email: 'kabir@example.edu', department: 'Mathematics', score: 91.8, fee: 17200 },
  ];
  department = 'All';

  get filteredStudents(): Student[] {
    return this.department === 'All'
      ? this.students
      : this.students.filter((student) => student.department === this.department);
  }
}
