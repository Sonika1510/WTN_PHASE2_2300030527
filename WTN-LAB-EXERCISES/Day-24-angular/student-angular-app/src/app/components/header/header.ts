import { Component, EventEmitter, Output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [MatButtonModule, MatIconModule, MatToolbarModule, RouterLink],
  template: `
    <mat-toolbar class="topbar">
      <button mat-icon-button type="button" aria-label="Open navigation" (click)="menuRequested.emit()">
        <mat-icon>menu</mat-icon>
      </button>
      <a class="brand" routerLink="/home"><span class="brand-mark">S</span> StudentHub</a>
      <span class="toolbar-spacer"></span>
      <span class="term-label">Angular learning project</span>
    </mat-toolbar>
  `,
  styles: [`
    .topbar { min-height: 72px; padding: 0 clamp(1rem, 4vw, 3.5rem); color: #163b38; background: #fff; border-bottom: 1px solid #e2ebe8; }
    .brand { display: inline-flex; align-items: center; gap: .7rem; color: inherit; text-decoration: none; font-weight: 750; letter-spacing: -.03em; }
    .brand-mark { display: grid; place-items: center; width: 34px; height: 34px; color: #fff; background: #167c73; border-radius: 11px; font-size: 1rem; }
    .toolbar-spacer { flex: 1; }
    .term-label { color: #70817d; font-size: .82rem; font-weight: 500; }
  `],
})
export class HeaderComponent {
  @Output() readonly menuRequested = new EventEmitter<void>();
}
