import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Student } from '../../models/student';

@Component({
  selector: 'app-student-card',
  standalone: true,
  imports: [MatButtonModule, MatIconModule],
  template: `
    <article class="student-card">
      <div class="avatar">{{ student.firstName.slice(0, 1) }}{{ student.lastName.slice(0, 1) }}</div>
      <div class="details">
        <div class="eyebrow">Student #{{ student.id }}</div>
        <h3>{{ student.firstName }} {{ student.lastName }}</h3>
        <p>{{ student.email }}</p>
        <span class="department">{{ student.department || 'Department not supplied by API' }}</span>
      </div>
      <button mat-stroked-button type="button" (click)="selected.emit(student)">
        <mat-icon>north_east</mat-icon> Select
      </button>
    </article>
  `,
  styles: [`
    .student-card { display: flex; align-items: center; gap: 1rem; padding: 1.1rem; background: #fff; border: 1px solid #e5edeb; border-radius: 16px; }
    .avatar { display: grid; flex: 0 0 48px; place-items: center; width: 48px; height: 48px; color: #12675f; background: #e2f3ef; border-radius: 15px; font-size: .85rem; font-weight: 700; }
    .details { flex: 1; min-width: 0; }
    .eyebrow { color: #889793; font-size: .7rem; font-weight: 700; letter-spacing: .09em; text-transform: uppercase; }
    h3 { margin: .2rem 0; color: #183f3b; font-size: 1rem; }
    p { overflow: hidden; margin: 0 0 .45rem; color: #778681; font-size: .8rem; text-overflow: ellipsis; }
    .department { color: #55716a; font-size: .72rem; }
    button { flex-shrink: 0; }
    mat-icon { width: 16px; height: 16px; margin-right: .2rem; font-size: 16px; }
    @media (max-width: 560px) { .student-card { align-items: flex-start; flex-wrap: wrap; } .student-card button { margin-left: 60px; } }
  `],
})
export class StudentCardComponent {
  @Input({ required: true }) student!: Student;
  @Output() readonly selected = new EventEmitter<Student>();
}
