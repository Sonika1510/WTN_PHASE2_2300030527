import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main>
      <h1>StudentHub</h1>
      <p>Angular routing and REST API practice.</p>
      <a routerLink="/students">Open student directory</a>
      <a routerLink="/add-student">Register a student</a>
    </main>
  `,
  styles: [`main { display: grid; gap: .75rem; max-width: 40rem; margin: 3rem auto; font: 1rem/1.5 system-ui, sans-serif; }`],
})
export class HomePageComponent {}
