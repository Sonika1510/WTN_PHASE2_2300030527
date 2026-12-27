import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  { path: 'home', loadComponent: () => import('./pages/home/home').then((m) => m.HomeComponent) },
  { path: 'students', loadComponent: () => import('./pages/students/student-list').then((m) => m.StudentComponent) },
  { path: 'students/:id', loadComponent: () => import('./pages/students/student-profile').then((m) => m.StudentProfileComponent) },
  { path: 'add-student', loadComponent: () => import('./pages/students/student-form').then((m) => m.StudentFormComponent) },
  { path: 'community', loadComponent: () => import('./pages/community/parent').then((m) => m.ParentComponent) },
  { path: '**', redirectTo: 'home' },
];
