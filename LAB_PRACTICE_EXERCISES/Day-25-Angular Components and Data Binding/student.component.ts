import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

interface Student {
  id: number;
  name: string;
  department: string;
  email: string;
  fee: number;
  joined: Date;
}

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, FormsModule],
  template: `
    <main class="profile">
      <p class="eyebrow">Student profile · {{ student.joined | date: 'mediumDate' }}</p>
      <h1>{{ student.name }}</h1>
      <p>{{ student.department }} · {{ student.email }}</p>

      <label>
        Edit profile name
        <input [(ngModel)]="student.name" name="studentName" />
      </label>

      <div class="actions">
        <button type="button" [disabled]="visitCount >= 5" (click)="recordVisit()">
          Record profile visit
        </button>
        <span>{{ visitCount }} visits</span>
      </div>

      <p>Annual fee: {{ student.fee | currency: 'INR' }}</p>
    </main>
  `,
  styles: [`
    .profile { max-width: 38rem; margin: 3rem auto; padding: 2rem; color: #173d38; background: #f2f8f6; border-radius: 1.25rem; font: 1rem/1.6 system-ui, sans-serif; }
    .eyebrow { color: #187d70; font-size: .75rem; font-weight: 700; text-transform: uppercase; }
    label { display: grid; gap: .45rem; margin: 1.5rem 0; }
    input, button { padding: .7rem .9rem; border: 1px solid #b9d1ca; border-radius: .6rem; font: inherit; }
    .actions { display: flex; align-items: center; gap: 1rem; }
  `],
})
export class StudentComponent {
  readonly student: Student = {
    id: 101,
    name: 'Aarav Mehta',
    department: 'Computer Science',
    email: 'aarav.mehta@example.edu',
    fee: 18750,
    joined: new Date('2025-08-12'),
  };
  visitCount = 0;

  recordVisit(): void {
    this.visitCount += 1;
  }
}
