export interface Identifiable {
  readonly id: number;
}

export interface ContactDetails {
  email: string;
}

export class Student implements Identifiable, ContactDetails {
  constructor(
    public readonly id: number,
    public firstName: string,
    public lastName: string,
    public email: string,
  ) {}

  getFullName(): string {
    return `${this.firstName} ${this.lastName}`;
  }

  getDetails(): string {
    return `Student #${this.id}: ${this.getFullName()} (${this.email})`;
  }
}
