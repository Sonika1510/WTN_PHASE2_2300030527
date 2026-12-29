import { AfterViewInit, Component, OnInit, ViewChild, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Student, StudentInput } from './student.model';
import { StudentService } from './student.service';

@Component({
  selector: 'app-confirm-delete-dialog',
  standalone: true,
  imports: [MatButtonModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>Delete student?</h2>
    <mat-dialog-content>This action removes the selected student record.</mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="false">Cancel</button>
      <button mat-flat-button color="warn" [mat-dialog-close]="true">Delete</button>
    </mat-dialog-actions>
  `,
})
export class ConfirmDeleteDialogComponent {}

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    FormsModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatSidenavModule,
    MatSortModule,
    MatTableModule,
    MatToolbarModule,
  ],
  template: `
    <mat-toolbar color="primary">
      <button mat-icon-button aria-label="Toggle navigation"><mat-icon>menu</mat-icon></button>
      <span>Student management</span>
    </mat-toolbar>
    <mat-sidenav-container class="layout">
      <mat-sidenav mode="side" opened>
        <nav><a href="#overview">Overview</a><a href="#students">Students</a></nav>
      </mat-sidenav>
      <mat-sidenav-content>
        <main class="dashboard" id="students">
          <h1>Student dashboard</h1>
          <form class="editor" (ngSubmit)="saveStudent()">
            <mat-form-field appearance="outline">
              <mat-label>First name</mat-label>
              <input matInput [(ngModel)]="draft.firstName" name="firstName" required />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Last name</mat-label>
              <input matInput [(ngModel)]="draft.lastName" name="lastName" required />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Email</mat-label>
              <input matInput [(ngModel)]="draft.email" name="email" type="email" required />
            </mat-form-field>
            <button mat-flat-button type="submit" [disabled]="saving">
              {{ editingId ? 'Update student' : 'Add student' }}
            </button>
            @if (editingId) { <button mat-button type="button" (click)="startAdding()">Cancel edit</button> }
          </form>
          @if (message) { <p>{{ message }}</p> }
          @if (errorMessage) { <p role="alert">{{ errorMessage }}</p> }
          <mat-form-field appearance="outline">
            <mat-label>Search students</mat-label>
            <input matInput (input)="applyFilter($event)" />
            <mat-icon matSuffix>search</mat-icon>
          </mat-form-field>
          <table mat-table [dataSource]="dataSource" matSort>
            <ng-container matColumnDef="name">
              <th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th>
              <td mat-cell *matCellDef="let student">{{ student.firstName }} {{ student.lastName }}</td>
            </ng-container>
            <ng-container matColumnDef="email">
              <th mat-header-cell *matHeaderCellDef>Email</th>
              <td mat-cell *matCellDef="let student">{{ student.email }}</td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef>Actions</th>
              <td mat-cell *matCellDef="let student">
                <button mat-icon-button aria-label="Edit student" (click)="editStudent(student)"><mat-icon>edit</mat-icon></button>
                <button mat-icon-button aria-label="Delete student" (click)="confirmDelete(student)"><mat-icon>delete</mat-icon></button>
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="columns"></tr>
            <tr mat-row *matRowDef="let row; columns: columns"></tr>
          </table>
          @if (loading) { <p>Loading students…</p> }
          @if (errorMessage && !students.length) { <button mat-button (click)="loadStudents()">Retry loading</button> }
          <mat-paginator [pageSize]="5" [pageSizeOptions]="[5, 10]" showFirstLastButtons />
        </main>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    .layout { min-height: 36rem; } mat-sidenav { width: 12rem; padding: 1rem; }
    nav { display: grid; gap: 1rem; } .dashboard { max-width: 62rem; margin: 2rem auto; padding: 0 1.5rem; }
    mat-form-field { width: min(100%, 28rem); } table { width: 100%; }
    .editor { display: flex; flex-wrap: wrap; align-items: center; gap: .75rem; }
  `],
})
export class StudentDashboardComponent implements OnInit, AfterViewInit {
  private readonly dialog = inject(MatDialog);
  private readonly studentService = inject(StudentService);
  readonly columns = ['name', 'email', 'actions'];
  readonly dataSource = new MatTableDataSource<Student>([]);
  @ViewChild(MatPaginator) paginator?: MatPaginator;
  @ViewChild(MatSort) sort?: MatSort;
  students: Student[] = [];
  draft: StudentInput = { firstName: '', lastName: '', email: '' };
  editingId: number | null = null;
  loading = true;
  saving = false;
  message = '';
  errorMessage = '';

  ngOnInit(): void {
    this.loadStudents();
  }

  ngAfterViewInit(): void {
    this.dataSource.paginator = this.paginator ?? null;
    this.dataSource.sort = this.sort ?? null;
  }

  loadStudents(): void {
    this.loading = true;
    this.errorMessage = '';
    this.studentService.getStudents().subscribe({
      next: (students) => {
        this.students = students;
        this.dataSource.data = students;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Could not load student records. Check the Spring Boot API.';
        this.loading = false;
      },
    });
  }

  startAdding(): void {
    this.editingId = null;
    this.draft = { firstName: '', lastName: '', email: '' };
  }

  editStudent(student: Student): void {
    this.editingId = student.id;
    this.draft = { firstName: student.firstName, lastName: student.lastName, email: student.email };
  }

  saveStudent(): void {
    this.saving = true;
    this.errorMessage = '';
    const request = this.editingId
      ? this.studentService.updateStudent(this.editingId, this.draft)
      : this.studentService.addStudent(this.draft);
    request.subscribe({
      next: () => {
        this.message = this.editingId ? 'Student updated.' : 'Student added.';
        this.saving = false;
        this.startAdding();
        this.loadStudents();
      },
      error: () => {
        this.errorMessage = 'Could not save this student.';
        this.saving = false;
      },
    });
  }

  applyFilter(event: Event): void {
    this.dataSource.filter = (event.target as HTMLInputElement).value.trim().toLowerCase();
    this.dataSource.paginator?.firstPage();
  }

  confirmDelete(student: Student): void {
    this.dialog.open(ConfirmDeleteDialogComponent, { data: { studentId: student.id } })
      .afterClosed().subscribe((confirmed: boolean) => {
        if (!confirmed) return;
        this.studentService.deleteStudent(student.id).subscribe({
          next: () => this.loadStudents(),
          error: () => this.errorMessage = 'Could not delete this student.',
        });
      });
  }
}
