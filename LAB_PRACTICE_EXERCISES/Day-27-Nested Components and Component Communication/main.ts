import { bootstrapApplication } from '@angular/platform-browser';
import { StudentParentComponent } from './student-parent.component';

bootstrapApplication(StudentParentComponent).catch((error: unknown) => console.error(error));
