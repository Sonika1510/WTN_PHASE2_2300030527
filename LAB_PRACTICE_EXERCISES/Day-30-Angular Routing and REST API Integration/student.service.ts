import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Student, StudentInput } from './student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/students';

  getStudents(): Observable<Student[]> {
    return this.http.get<Student[]>(this.url);
  }

  getStudentById(id: number): Observable<Student> {
    return this.http.get<Student>(`${this.url}/${id}`);
  }

  addStudent(student: StudentInput): Observable<Student> {
    return this.http.post<Student>(this.url, student);
  }

  updateStudent(id: number, student: StudentInput): Observable<Student> {
    return this.http.put<Student>(`${this.url}/${id}`, student);
  }

  deleteStudent(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
