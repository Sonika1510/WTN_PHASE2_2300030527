import { bootstrapApplication } from '@angular/platform-browser';
import { StudentServiceDemoComponent } from './student.component';

bootstrapApplication(StudentServiceDemoComponent).catch((error: unknown) => console.error(error));
