import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Student } from './student.model';

@Component({
  selector: 'app-student-card',
  standalone: true,
  template: `
    <article class="student-card">
      <div>
        <h2>{{ student.name }}</h2>
        <p>{{ student.department }} · {{ student.email }}</p>
      </div>
      <button type="button" (click)="selected.emit(student)">Select student</button>
    </article>
  `,
  styles: [`
    .student-card { display: flex; align-items: center; justify-content: space-between; gap: 1rem; padding: 1rem; background: #fff; border: 1px solid #dce8e4; border-radius: .8rem; }
    h2, p { margin: 0; }
    p { margin-top: .35rem; color: #647a74; }
    button { padding: .6rem .8rem; color: white; background: #147c70; border: 0; border-radius: .5rem; cursor: pointer; }
  `],
})
export class StudentCardComponent {
  @Input({ required: true }) student!: Student;
  @Output() readonly selected = new EventEmitter<Student>();
}
