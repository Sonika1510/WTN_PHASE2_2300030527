import {
  AfterContentChecked,
  AfterContentInit,
  AfterViewChecked,
  AfterViewInit,
  Component,
  DoCheck,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  SimpleChanges,
} from '@angular/core';
import { Student } from '../../models/student';

@Component({
  selector: 'app-lifecycle-demo',
  standalone: true,
  template: `
    <div class="lifecycle-card">
      <div class="eyebrow">Lifecycle methods</div>
      <h3>{{ student ? student.firstName + ' ' + student.lastName : 'Waiting for a selection' }}</h3>
      <p>Open the browser console, then select a student to observe initialization, input changes, checks, and cleanup.</p>
      <ng-content />
    </div>
  `,
  styles: [`
    .lifecycle-card { padding: 1.25rem; background: #f0f7f5; border: 1px solid #dcebe7; border-radius: 15px; }
    .eyebrow { color: #168076; font-size: .68rem; font-weight: 750; letter-spacing: .1em; text-transform: uppercase; }
    h3 { margin: .35rem 0; color: #153f3a; font-size: 1rem; }
    p { margin: 0; color: #667a75; font-size: .82rem; line-height: 1.5; }
  `],
})
export class LifecycleDemoComponent implements OnChanges, OnInit, DoCheck, AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() student: Student | null = null;
  private checkCount = 0;

  ngOnChanges(changes: SimpleChanges): void {
    console.log('[lifecycle] ngOnChanges', changes['student']?.currentValue);
  }

  ngOnInit(): void {
    console.log('[lifecycle] ngOnInit');
  }

  ngDoCheck(): void {
    this.checkCount += 1;
    if (this.checkCount === 1) console.log('[lifecycle] ngDoCheck');
  }

  ngAfterContentInit(): void {
    console.log('[lifecycle] ngAfterContentInit');
  }

  ngAfterContentChecked(): void {
    if (this.checkCount === 1) console.log('[lifecycle] ngAfterContentChecked');
  }

  ngAfterViewInit(): void {
    console.log('[lifecycle] ngAfterViewInit');
  }

  ngAfterViewChecked(): void {
    if (this.checkCount === 1) console.log('[lifecycle] ngAfterViewChecked');
  }

  ngOnDestroy(): void {
    console.log('[lifecycle] ngOnDestroy');
  }
}
