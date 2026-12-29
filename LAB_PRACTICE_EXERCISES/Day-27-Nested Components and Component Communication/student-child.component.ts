import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Student } from './student.model';
import { StudentCardComponent } from './student-card.component';

@Component({
  selector: 'app-student-child',
  standalone: true,
  imports: [StudentCardComponent],
  template: `
    <section class="student-grid">
      @for (student of students; track student.id) {
        <app-student-card [student]="student" (selected)="studentSelected.emit($event)" />
      } @empty {
        <p>No student cards to show.</p>
      }
    </section>
  `,
  styles: [`.student-grid { display: grid; gap: .75rem; }`],
})
export class StudentChildComponent {
  @Input({ required: true }) students: Student[] = [];
  @Output() readonly studentSelected = new EventEmitter<Student>();
}
