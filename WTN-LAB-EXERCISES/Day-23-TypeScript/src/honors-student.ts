import { Student } from "./student";

export class HonorsStudent extends Student {
  constructor(
    id: number,
    firstName: string,
    lastName: string,
    email: string,
    public honors: string,
  ) {
    super(id, firstName, lastName, email);
  }

  override getDetails(): string {
    return `${super.getDetails()} — Honors: ${this.honors}`;
  }
}
