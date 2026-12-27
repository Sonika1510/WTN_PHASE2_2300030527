export interface Student {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  /** Optional UI field: the Day-13 student API does not currently persist department. */
  department?: string;
}

export interface StudentInput {
  firstName: string;
  lastName: string;
  email: string;
}
