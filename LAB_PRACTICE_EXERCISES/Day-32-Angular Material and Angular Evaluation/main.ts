import { provideHttpClient } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';
import { StudentDashboardComponent } from './student-dashboard.component';

bootstrapApplication(StudentDashboardComponent, {
  providers: [provideHttpClient()],
}).catch((error: unknown) => console.error(error));
