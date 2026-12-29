import { provideHttpClient } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';
import { StudentRegistrationComponent } from './student-registration.component';

bootstrapApplication(StudentRegistrationComponent, {
  providers: [provideHttpClient()],
}).catch((error: unknown) => console.error(error));
