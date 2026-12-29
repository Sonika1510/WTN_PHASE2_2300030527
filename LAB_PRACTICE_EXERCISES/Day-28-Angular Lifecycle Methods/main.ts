import { bootstrapApplication } from '@angular/platform-browser';
import { LifecycleHostComponent } from './lifecycle-host.component';

bootstrapApplication(LifecycleHostComponent).catch((error: unknown) => console.error(error));
