export function runBasicsExamples(): void {
  console.log("\nExercise 2: TypeScript basics");

  // Variables and data types
  const courseName: string = "TypeScript Fundamentals";
  let lessonNumber: number = 23;
  const isBeginnerFriendly: boolean = true;
  const optionalNote: string | null = null;

  console.log(`Lesson ${lessonNumber}: ${courseName}`);
  console.log(`Beginner friendly: ${isBeginnerFriendly}`);
  console.log(`Optional note: ${optionalNote ?? "none"}`);

  // Arrays
  const scores: number[] = [82, 95, 76, 88];
  const topics: string[] = ["variables", "functions", "classes"];
  console.log("Topics:", topics.join(", "));

  // Functions with typed parameters and return values
  function calculateAverage(values: number[]): number {
    if (values.length === 0) return 0;
    const total = values.reduce((sum, value) => sum + value, 0);
    return total / values.length;
  }

  function getResult(score: number): string {
    if (score >= 90) return "Excellent";
    if (score >= 75) return "Pass";
    return "Needs more practice";
  }

  lessonNumber += 1;
  console.log(`Next lesson number: ${lessonNumber}`);
  console.log(`Average score: ${calculateAverage(scores).toFixed(1)}`);

  // Loops and conditions
  for (let index = 0; index < scores.length; index += 1) {
    const score = scores[index];
    console.log(`Score ${index + 1}: ${score} — ${getResult(score)}`);
  }

  for (const topic of topics) {
    console.log(`Practice topic: ${topic}`);
  }
}
