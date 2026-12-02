package student;

import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * Main application demonstrating Part A — Assignment 1 and Assignment 2.
 */
public class StudentApp {

    public static void main(String[] args) {
        StudentService service = new StudentService();
        List<Student> students = StudentData.getSampleStudents();

        System.out.println("=================================================================");
        System.out.println("  HCL PART A - ASSIGNMENTS 1 & 2: STUDENT MANAGEMENT SYSTEM");
        System.out.println("=================================================================");
        System.out.println("Total students stored: " + students.size());

        // Assignment 1: Predicate -> Function -> Consumer
        System.out.println("\n--- Assignment 1: Passed Students (Predicate -> Function -> Consumer) ---");
        service.printPassedStudents(students, StudentService.PRINT_STUDENT);

        // Assignment 2 - Task 1: Stream Statistics
        long passedCount = service.countPassedStudents(students);
        OptionalInt highestMark = service.findHighestMark(students);
        OptionalDouble averageMark = service.calculateAverageMark(students);

        System.out.println("\n--- Assignment 2 (Task 1): Stream API Statistics ---");
        System.out.println("  Passed Students (>= 50): " + passedCount);
        System.out.println("  Highest Mark (All):      "
                + (highestMark.isPresent() ? highestMark.getAsInt() : "N/A"));
        System.out.printf("  Average Mark (All):      %.2f%n", averageMark.orElse(0.0));

        // Assignment 2 - Task 2: Optional Student Search
        System.out.println("\n--- Assignment 2 (Task 2): Optional Student Search ---");
        int existingId = 105;
        int missingId = 999;

        service.findStudentById(students, existingId).ifPresentOrElse(
                student -> System.out.println("  [FOUND] ID " + existingId + " -> "
                        + StudentService.TO_DISPLAY_STRING.apply(student)),
                () -> System.out.println("  [NOT FOUND] No student found with ID " + existingId)
        );

        String missingResult = service.findStudentById(students, missingId)
                .map(StudentService.TO_DISPLAY_STRING)
                .orElse("[NOT FOUND] Student ID " + missingId + " does not exist (handled safely via Optional).");
        System.out.println("  " + missingResult);

        // Assignment 2 - Task 4: Switch Expression Grade Mapping Examples
        System.out.println("\n--- Assignment 2 (Task 4): Switch Expression Grade Mapping ---");
        int[] sampleMarks = {95, 84, 76, 65, 50, 39};
        for (int mark : sampleMarks) {
            System.out.printf("  Marks: %3d -> Grade: %s%n", mark, GradeCalculator.calculateGrade(mark));
        }

        try {
            GradeCalculator.calculateGrade(105);
        } catch (IllegalArgumentException ex) {
            System.out.println("  Validation check for mark 105: " + ex.getMessage());
        }

        // Assignment 2 - Task 3: Text Block Report
        System.out.println("\n--- Assignment 2 (Task 3): Text Block Report ---");
        System.out.print(service.buildTextBlockReport(students));
    }
}
