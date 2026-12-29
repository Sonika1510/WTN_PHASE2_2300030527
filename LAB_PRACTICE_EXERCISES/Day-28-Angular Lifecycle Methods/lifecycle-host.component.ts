import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LifecycleDemoComponent, Student } from './lifecycle-demo.component';

@Component({
  selector: 'app-lifecycle-host',
  standalone: true,
  imports: [FormsModule, LifecycleDemoComponent],
  template: `
    <main class="host">
      <h1>Lifecycle hooks</h1>
      <label>
        Change the student input
        <select [(ngModel)]="selectedId" name="student">
          @for (student of students; track student.id) {
            <option [ngValue]="student.id">{{ student.name }}</option>
          }
        </select>
      </label>
      <button type="button" (click)="showChild = !showChild">
        {{ showChild ? 'Destroy child component' : 'Create child component' }}
      </button>
      @if (showChild) {
        <app-lifecycle-demo [student]="selectedStudent">
          <p>Projected content exercises content lifecycle hooks.</p>
        </app-lifecycle-demo>
      }
    </main>
  `,
  styles: [`.host { display: grid; gap: 1rem; max-width: 42rem; margin: 2rem auto; font: 1rem/1.5 system-ui, sans-serif; } select, button { width: fit-content; padding: .65rem .8rem; }`],
})
export class LifecycleHostComponent implements OnInit {
  students: Student[] = [];
  selectedId = 101;
  showChild = true;

  get selectedStudent(): Student | null {
    return this.students.find((student) => student.id === this.selectedId) ?? null;
  }

  ngOnInit(): void {
    this.students = [
      { id: 101, name: 'Aarav Mehta' },
      { id: 102, name: 'Mira Shah' },
      { id: 103, name: 'Kabir Rao' },
    ];
    console.log('[lifecycle-host] loaded student records');
  }
}
