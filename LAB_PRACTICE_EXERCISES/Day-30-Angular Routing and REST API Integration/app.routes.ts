import { Routes } from '@angular/router';
import { StudentProfilePageComponent } from './student-profile-page.component';
import { StudentsPageComponent } from './students-page.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  { path: 'home', loadComponent: () => import('./home-page.component').then((module) => module.HomePageComponent) },
  { path: 'students', component: StudentsPageComponent },
  { path: 'students/:id', component: StudentProfilePageComponent },
  { path: 'add-student', loadComponent: () => import('./student-registration-page.component').then((module) => module.StudentRegistrationPageComponent) },
  { path: '**', redirectTo: 'home' },
];
