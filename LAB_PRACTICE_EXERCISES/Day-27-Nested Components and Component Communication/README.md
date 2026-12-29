# Day 27: Nested Components and Component Communication

This day contains a standalone parent, child, and reusable card component; the integrated app also has the same exercise in [Day 24](../Day-24-angular/student-angular-app/).

## Exercises

- Parent and child standalone components.
- Parent-to-child student data using `@Input`.
- Child-to-parent selection using `@Output` and `EventEmitter`.
- Reusable student cards rendered for multiple students.

## Source map

- [Parent component](student-parent.component.ts)
- [Child component](student-child.component.ts)
- [Reusable student card](student-card.component.ts)
- [Shared student model](student.model.ts)
- [Bootstrap entry point](main.ts)

## Screenshot

![Parent and child student card communication](screenshots/component-communication.png)

Selecting a card emits a student through the child and card outputs; the parent updates its selected-student panel.
