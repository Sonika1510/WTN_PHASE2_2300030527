import { bootstrapApplication } from '@angular/platform-browser';
import { StudentListComponent } from './student-list.component';

bootstrapApplication(StudentListComponent).catch((error: unknown) => console.error(error));
