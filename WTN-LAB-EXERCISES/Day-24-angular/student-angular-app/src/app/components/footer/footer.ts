import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  standalone: true,
  template: `
    <footer class="footer">
      <span>StudentHub</span>
      <span>Angular CLI · Components · Services · Forms</span>
    </footer>
  `,
  styles: [`
    .footer { display: flex; justify-content: space-between; gap: 1rem; padding: 1.5rem 0; color: #7a8b87; border-top: 1px solid #e2ebe8; font-size: .78rem; }
    @media (max-width: 600px) { .footer { flex-direction: column; } }
  `],
})
export class FooterComponent {}
