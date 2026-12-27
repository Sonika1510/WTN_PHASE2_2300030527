import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Student } from '../../models/student';
import { StudentCardComponent } from '../student-card/student-card';

@Component({
  selector: 'app-child',
  standalone: true,
  imports: [StudentCardComponent],
  template: `
    <div class="cards">
      @for (student of students; track student.id) {
        <app-student-card [student]="student" (selected)="studentSelected.emit($event)" />
      } @empty {
        <div class="empty-state">No student cards to display yet. Add students through the registration form.</div>
      }
    </div>
  `,
  styles: [`.cards { display: grid; gap: .8rem; } .empty-state { padding: 1.5rem; color: #6c7b77; background: #fff; border: 1px dashed #cbdad6; border-radius: 14px; }`],
})
export class ChildComponent {
  @Input({ required: true }) students: Student[] = [];
  @Output() readonly studentSelected = new EventEmitter<Student>();
}
