import { CommonModule, CurrencyPipe, DatePipe, DecimalPipe, LowerCasePipe, UpperCasePipe } from '@angular/common';
import { AfterViewInit, ChangeDetectorRef, Component, OnInit, ViewChild, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { ConfirmDialogComponent } from '../../components/confirm-dialog/confirm-dialog';
import { Student } from '../../models/student';
import { StudentService } from '../../services/student.service';

type LoadState = 'loading' | 'ready' | 'error';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [
    CommonModule, CurrencyPipe, DatePipe, DecimalPipe, LowerCasePipe, UpperCasePipe,
    MatButtonModule, MatDialogModule, MatFormFieldModule, MatIconModule, MatInputModule,
    MatPaginatorModule, MatSelectModule, MatSortModule, MatTableModule, RouterLink,
  ],
  template: `
    <section class="page-heading">
      <div><div class="eyebrow">Student records · {{ today | date: 'mediumDate' }}</div><h1>Student directory</h1><p>Search, sort, page through, and open the student records served by Spring Boot.</p></div>
      <a mat-flat-button routerLink="/add-student"><mat-icon>person_add</mat-icon> Add student</a>
    </section>

    <section class="summary-row">
      <div class="summary-card"><span class="summary-icon"><mat-icon>groups</mat-icon></span><div><small>Loaded records</small><strong>{{ students.length | number: '1.0-0' }}</strong></div></div>
      <div class="summary-card"><span class="summary-icon peach"><mat-icon>payments</mat-icon></span><div><small>Reference fee</small><strong>{{ referenceFee | currency: 'INR': 'symbol': '1.0-0' }}</strong></div></div>
      <div class="summary-card"><span class="summary-icon lavender"><mat-icon>filter_alt</mat-icon></span><div><small>Departments</small><strong>{{ departments.length - 1 | number }}</strong></div></div>
    </section>

    <section class="panel">
      <div class="filter-row">
        <mat-form-field appearance="outline" class="search-field">
          <mat-label>Search by name or email</mat-label>
          <input matInput [value]="searchText" (input)="setSearch($any($event.target).value)" placeholder="Start typing…">
          <mat-icon matSuffix>search</mat-icon>
        </mat-form-field>
        <mat-form-field appearance="outline" class="department-field">
          <mat-label>Department</mat-label>
          <mat-select [value]="selectedDepartment" (selectionChange)="setDepartment($event.value)">
            @for (department of departments; track department) {
              <mat-option [value]="department">{{ department }}</mat-option>
            }
          </mat-select>
        </mat-form-field>
      </div>

      @switch (loadState) {
        @case ('loading') { <div class="message-state"><mat-icon>hourglass_top</mat-icon><span>Loading student records…</span></div> }
        @case ('error') { <div class="message-state error-state"><mat-icon>cloud_off</mat-icon><span>{{ errorMessage }}</span><button mat-button type="button" (click)="loadStudents()">Retry</button></div> }
        @case ('ready') {
          @if (students.length > 0) {
            <div class="table-wrap">
              <table mat-table [dataSource]="dataSource" matSort>
                <ng-container matColumnDef="student">
                  <th mat-header-cell *matHeaderCellDef mat-sort-header="firstName">Student</th>
                  <td mat-cell *matCellDef="let student"><a class="student-name" [routerLink]="['/students', student.id]">{{ student.firstName | uppercase }} {{ student.lastName }}</a><span class="student-id">ID {{ student.id }}</span></td>
                </ng-container>
                <ng-container matColumnDef="email">
                  <th mat-header-cell *matHeaderCellDef>Email</th>
                  <td mat-cell *matCellDef="let student">{{ student.email | lowercase }}</td>
                </ng-container>
                <ng-container matColumnDef="department">
                  <th mat-header-cell *matHeaderCellDef mat-sort-header="department">Department</th>
                  <td mat-cell *matCellDef="let student"><span class="department-pill" [ngClass]="departmentOf(student) === 'Not supplied' ? 'muted-pill' : 'active-pill'" [ngStyle]="{ 'border-color': departmentOf(student) === 'Not supplied' ? '#d6e2df' : '#bfe5d8' }">{{ departmentOf(student) }}</span></td>
                </ng-container>
                <ng-container matColumnDef="actions">
                  <th mat-header-cell *matHeaderCellDef>Actions</th>
                  <td mat-cell *matCellDef="let student" class="actions-cell">
                    <a mat-icon-button [routerLink]="['/students', student.id]" aria-label="View student"><mat-icon>visibility</mat-icon></a>
                    <a mat-icon-button [routerLink]="['/add-student']" [queryParams]="{ id: student.id }" aria-label="Edit student"><mat-icon>edit</mat-icon></a>
                    <button mat-icon-button type="button" aria-label="Delete student" (click)="confirmDelete(student)"><mat-icon>delete_outline</mat-icon></button>
                  </td>
                </ng-container>
                <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
                <tr mat-row *matRowDef="let row; columns: displayedColumns"></tr>
                <tr class="mat-row" *matNoDataRow><td class="mat-cell no-matches" colspan="4">No students match these filters.</td></tr>
              </table>
            </div>
            <mat-paginator [pageSize]="8" [pageSizeOptions]="[5, 8, 15]" showFirstLastButtons aria-label="Student table pages" />
          } @else {
            <div class="message-state"><mat-icon>person_search</mat-icon><span>No student records yet. Add a student to get started.</span></div>
          }
        }
      }
    </section>

    <section class="directive-lab panel">
      <div><div class="eyebrow">Template syntax lab</div><h2>Control flow and directives</h2><p>Built-in control flow appears above. These examples show the older structural directive syntax too.</p></div>
      <ng-container *ngIf="students.length > 0; else legacyEmpty">
        <p class="legacy-line">*ngIf says there are {{ students.length | number }} students; *ngFor renders the first few below.</p>
        <div class="legacy-list"><span *ngFor="let student of students | slice: 0 : 3">{{ student.firstName }} {{ student.lastName }}</span></div>
      </ng-container>
      <ng-template #legacyEmpty><p class="legacy-line">*ngIf shows this fallback while the API list is empty.</p></ng-template>
      <div [ngSwitch]="students.length > 0" class="switch-example">
        <span *ngSwitchCase="true">*ngSwitchCase: records are available.</span>
        <span *ngSwitchDefault>*ngSwitchDefault: no records yet.</span>
      </div>
      <div class="pipe-line">Pipe samples: {{ 'student profile' | titlecase }} · {{ today | date: 'longDate' }} · {{ 85.678 | number: '1.1-2' }}</div>
    </section>
  `,
  styleUrl: './student-list.scss',
})
export class StudentComponent implements OnInit, AfterViewInit {
  private readonly studentService = inject(StudentService);
  private readonly dialog = inject(MatDialog);
  private readonly changeDetector = inject(ChangeDetectorRef);
  readonly today = new Date();
  readonly referenceFee = 18750;
  readonly displayedColumns = ['student', 'email', 'department', 'actions'];
  readonly dataSource = new MatTableDataSource<Student>([]);
  students: Student[] = [];
  departments = ['All'];
  selectedDepartment = 'All';
  searchText = '';
  loadState: LoadState = 'loading';
  errorMessage = '';

  @ViewChild(MatPaginator) set paginator(paginator: MatPaginator | undefined) {
    if (paginator) this.dataSource.paginator = paginator;
  }

  @ViewChild(MatSort) set sort(sort: MatSort | undefined) {
    if (sort) this.dataSource.sort = sort;
  }

  ngOnInit(): void {
    this.dataSource.filterPredicate = (student, filter) => {
      const criteria = JSON.parse(filter) as { search: string; department: string };
      const searchable = `${student.firstName} ${student.lastName} ${student.email}`.toLowerCase();
      const matchesSearch = searchable.includes(criteria.search);
      const matchesDepartment = criteria.department === 'All' || this.departmentOf(student) === criteria.department;
      return matchesSearch && matchesDepartment;
    };
    this.dataSource.sortingDataAccessor = (student, property) => {
      if (property === 'department') return this.departmentOf(student).toLowerCase();
      return String(student[property as keyof Student] ?? '').toLowerCase();
    };
    this.loadStudents();
  }

  ngAfterViewInit(): void {
    this.dataSource.sortingDataAccessor = (student, property) =>
      property === 'department' ? this.departmentOf(student).toLowerCase() : String(student[property as keyof Student] ?? '').toLowerCase();
  }

  loadStudents(): void {
    this.loadState = 'loading';
    this.errorMessage = '';
    this.studentService.getStudents().subscribe({
      next: (students) => {
        this.students = students;
        this.dataSource.data = students;
        this.departments = ['All', ...new Set(students.map((student) => this.departmentOf(student)))];
        this.applyFilter();
        this.loadState = 'ready';
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.loadState = 'error';
        this.errorMessage = 'Could not load records. Check that the student-service is running on port 8081.';
        this.changeDetector.markForCheck();
      },
    });
  }

  departmentOf(student: Student): string {
    return student.department?.trim() || 'Not supplied';
  }

  setSearch(value: string): void {
    this.searchText = value;
    this.applyFilter();
  }

  setDepartment(value: string): void {
    this.selectedDepartment = value;
    this.applyFilter();
  }

  confirmDelete(student: Student): void {
    this.dialog.open(ConfirmDialogComponent, { data: { studentName: `${student.firstName} ${student.lastName}` } })
      .afterClosed().subscribe((confirmed: boolean) => {
        if (!confirmed) return;
        this.studentService.deleteStudent(student.id).subscribe({
          next: () => this.loadStudents(),
          error: () => {
            this.errorMessage = 'Delete failed. Check the API and try again.';
            this.changeDetector.markForCheck();
          },
        });
      });
  }

  private applyFilter(): void {
    this.dataSource.filter = JSON.stringify({ search: this.searchText.trim().toLowerCase(), department: this.selectedDepartment });
    this.dataSource.paginator?.firstPage();
  }
}
