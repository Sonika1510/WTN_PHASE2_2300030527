import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header>
      <a routerLink="/home">StudentHub</a>
      <nav>
        <a routerLink="/home" routerLinkActive="active">Home</a>
        <a routerLink="/students" routerLinkActive="active">Students</a>
        <a routerLink="/add-student" routerLinkActive="active">Add student</a>
      </nav>
    </header>
    <router-outlet />
  `,
  styles: [`header { display: flex; justify-content: space-between; padding: 1rem 2rem; background: #eaf3f0; font: 1rem system-ui, sans-serif; } nav { display: flex; gap: 1rem; } .active { color: #147c70; font-weight: 700; }`],
})
export class AppComponent {}
