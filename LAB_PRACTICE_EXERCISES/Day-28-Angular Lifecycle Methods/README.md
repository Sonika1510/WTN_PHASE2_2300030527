# Day 28: Angular Lifecycle Methods

This day contains standalone lifecycle host and child components, as well as an integrated example in [Day 24](../Day-24-angular/student-angular-app/).

## Exercises

- Demonstrates `ngOnChanges`, `ngOnInit`, `ngDoCheck`, `ngAfterContentInit`, `ngAfterContentChecked`, `ngAfterViewInit`, `ngAfterViewChecked`, and `ngOnDestroy`.
- Loads student records in `ngOnInit` and passes a selected student as an input.
- Logs lifecycle execution in the browser console.

## Source map

- [Lifecycle demo component](lifecycle-demo.component.ts)
- [Lifecycle host component](lifecycle-host.component.ts)
- [Bootstrap entry point](main.ts)

## Screenshot

![Lifecycle hook input demonstration](screenshots/lifecycle-demo.png)

Open the browser console, select a different student, and toggle the child component to see input-change and cleanup logs.
