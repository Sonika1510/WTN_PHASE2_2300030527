import { bootstrapApplication } from '@angular/platform-browser';
import { StudentComponent } from './student.component';

bootstrapApplication(StudentComponent).catch((error: unknown) => console.error(error));
