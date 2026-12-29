export interface Student {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
}

export type StudentInput = Omit<Student, 'id'>;
