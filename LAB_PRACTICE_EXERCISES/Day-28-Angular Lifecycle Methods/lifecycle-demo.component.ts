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

export interface Student {
  id: number;
  name: string;
}

@Component({
  selector: 'app-lifecycle-demo',
  standalone: true,
  template: `
    <article class="lifecycle-card">
      <h2>{{ student?.name ?? 'Choose a student' }}</h2>
      <p>Open the console and change the input to observe the lifecycle hook order.</p>
      <ng-content />
    </article>
  `,
  styles: [`.lifecycle-card { padding: 1.25rem; background: #f0f7f5; border: 1px solid #dcebe7; border-radius: 1rem; font: 1rem/1.5 system-ui, sans-serif; }`],
})
export class LifecycleDemoComponent implements
  OnChanges,
  OnInit,
  DoCheck,
  AfterContentInit,
  AfterContentChecked,
  AfterViewInit,
  AfterViewChecked,
  OnDestroy {
  @Input() student: Student | null = null;

  ngOnChanges(changes: SimpleChanges): void {
    console.log('[lifecycle] ngOnChanges', changes['student']);
  }

  ngOnInit(): void {
    console.log('[lifecycle] ngOnInit');
  }

  ngDoCheck(): void {
    console.log('[lifecycle] ngDoCheck');
  }

  ngAfterContentInit(): void {
    console.log('[lifecycle] ngAfterContentInit');
  }

  ngAfterContentChecked(): void {
    console.log('[lifecycle] ngAfterContentChecked');
  }

  ngAfterViewInit(): void {
    console.log('[lifecycle] ngAfterViewInit');
  }

  ngAfterViewChecked(): void {
    console.log('[lifecycle] ngAfterViewChecked');
  }

  ngOnDestroy(): void {
    console.log('[lifecycle] ngOnDestroy');
  }
}
