package com.assignment.modernjava;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * HCL Assignment 1 — Modern Java (8-21): Student Management System.
 *
 * Demonstrates:
 * - Java Records (Student)
 * - Built-in Functional Interfaces: Predicate, Function, Consumer
 * - Streams API: filter, mapToInt, count, max, average (over all students cleanly)
 * - Optional: safe ID lookup without unsafe .get() calls
 * - Text Blocks (""") for formatted multi-line reports
 * - Switch Expressions for clean mark-to-grade mapping
 */
public class StudentManagement {

    public static final int PASSING_MARKS = 50;

    /**
     * Predicate<Student>: tests whether a student passed (marks >= 50).
     */
    public static final Predicate<Student> PASSED_STUDENT = student -> student.marks() >= PASSING_MARKS;

    /**
     * Function<Student, String>: formats student ID, name, and marks into a readable line.
     */
    public static final Function<Student, String> STUDENT_FORMATTER = student ->
            String.format("ID: %-3d | Name: %-18s | Marks: %3d",
                    student.id(), student.name(), student.marks());

    /**
     * Consumer<String>: prints a formatted student display string.
     */
    public static final Consumer<String> CONSOLE_PRINTER = line -> System.out.println("  " + line);

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("       HCL ASSIGNMENT 1: MODERN JAVA (8-21) - STUDENT MANAGER");
        System.out.println("=================================================================");

        // 1. Create at least ten realistic student records
        List<Student> students = createSampleStudents();

        // 2. Display all students
        System.out.println("\n1. All Registered Students (" + students.size() + "):");
        students.stream()
                .map(STUDENT_FORMATTER)
                .forEach(CONSOLE_PRINTER);

        // 3, 4, 5. Filter passed students (Predicate), format (Function), print (Consumer)
        System.out.println("\n2. Passed Students (Marks >= " + PASSING_MARKS + ") [Predicate -> Function -> Consumer]:");
        printPassedStudents(students, CONSOLE_PRINTER);

        // 6. Stream API statistics (highest & average calculated across ALL students)
        long passedCount = countPassedStudents(students);
        OptionalInt highestMark = findHighestMark(students);
        OptionalDouble averageMark = calculateAverageMark(students);

        System.out.println("\n3. Stream Statistics (Calculated across ALL " + students.size() + " students):");
        System.out.println("  Passed Student Count (marks >= 50): " + passedCount);
        System.out.println("  Highest Mark (all students):        "
                + (highestMark.isPresent() ? highestMark.getAsInt() : "N/A"));
        System.out.printf("  Average Mark (all students):        %.2f%n",
                averageMark.orElse(0.0));

        // 7. Optional student search (existing ID vs missing ID)
        System.out.println("\n4. Optional Student Search by ID:");
        int existingId = 104;
        int missingId = 999;

        findStudentById(students, existingId).ifPresentOrElse(
                s -> System.out.println("  Found ID " + existingId + ": " + STUDENT_FORMATTER.apply(s)),
                () -> System.out.println("  Student ID " + existingId + " was not found.")
        );

        String missingSearchMessage = findStudentById(students, missingId)
                .map(STUDENT_FORMATTER)
                .orElse("Student ID " + missingId + " not found (handled safely without null checks).");
        System.out.println("  Search ID " + missingId + ": " + missingSearchMessage);

        // 8. Text-block formatted summary report
        System.out.println("\n5. Formatted Student Performance Report (Text Block):");
        System.out.println(buildStudentReport(students));

        // 9. Switch expression grading scale output
        System.out.println("6. Student Grades (Switch Expression):");
        students.forEach(s -> System.out.printf("  %s | Grade: %s%n",
                STUDENT_FORMATTER.apply(s), calculateGrade(s.marks())));
    }

    /**
     * Creates 12 deterministic student records spanning grades A through F,
     * including boundary mark 50 and marks below 50.
     */
    public static List<Student> createSampleStudents() {
        return List.of(
                new Student(101, "Aarav Sharma", 96),
                new Student(102, "Diya Nair", 85),
                new Student(103, "Karthik Rao", 74),
                new Student(104, "Meera Krishnan", 63),
                new Student(105, "Rohan Verma", 55),
                new Student(106, "Sneha Iyer", 50),   // exact pass boundary
                new Student(107, "Vikram Das", 48),   // just below pass boundary
                new Student(108, "Pooja Patel", 32),
                new Student(109, "Arjun Menon", 90),  // exact A boundary
                new Student(110, "Neha Gupta", 80),   // exact B boundary
                new Student(111, "Siddharth Joshi", 60), // exact D boundary
                new Student(112, "Kavya Reddy", 42)
        );
    }

    /**
     * Composes Predicate, Function, and Consumer without duplicating filtering/formatting logic.
     */
    public static void printPassedStudents(List<Student> students, Consumer<String> printer) {
        if (students == null || printer == null) {
            return;
        }
        students.stream()
                .filter(Objects::nonNull)
                .filter(PASSED_STUDENT)
                .map(STUDENT_FORMATTER)
                .forEach(printer);
    }

    /**
     * Counts students who scored 50 or above. Handles null/empty lists safely.
     */
    public static long countPassedStudents(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0L;
        }
        return students.stream()
                .filter(Objects::nonNull)
                .filter(PASSED_STUDENT)
                .count();
    }

    /**
     * Finds the highest mark across ALL students in the provided collection.
     */
    public static OptionalInt findHighestMark(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalInt.empty();
        }
        return students.stream()
                .filter(Objects::nonNull)
                .mapToInt(Student::marks)
                .max();
    }

    /**
     * Calculates the average mark across ALL students in the provided collection.
     */
    public static OptionalDouble calculateAverageMark(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalDouble.empty();
        }
        return students.stream()
                .filter(Objects::nonNull)
                .mapToInt(Student::marks)
                .average();
    }

    /**
     * Searches for a student by ID and returns Optional<Student> to avoid unsafe null returns.
     */
    public static Optional<Student> findStudentById(List<Student> students, int studentId) {
        if (students == null || studentId <= 0) {
            return Optional.empty();
        }
        return students.stream()
                .filter(Objects::nonNull)
                .filter(student -> student.id() == studentId)
                .findFirst();
    }

    /**
     * Maps marks (0-100) to letter grades using a Java switch expression.
     *
     * Grading Scale:
     * - 90-100 : A
     * - 80-89  : B
     * - 70-79  : C
     * - 60-69  : D
     * - 50-59  : E
     * - 0-49   : F (Below 50)
     */
    public static String calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100. Given: " + marks);
        }
        return switch (marks / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> "D";
            case 5 -> "E";
            default -> "F";
        };
    }

    /**
     * Generates a formatted summary report using a Java Text Block (""").
     * Highest mark and average mark are computed across ALL students in the collection.
     */
    public static String buildStudentReport(List<Student> students) {
        List<Student> safeList = (students == null)
                ? List.of()
                : students.stream().filter(Objects::nonNull).toList();

        int totalCount = safeList.size();
        long passedCount = countPassedStudents(safeList);
        long failedCount = totalCount - passedCount;
        OptionalInt highest = findHighestMark(safeList);
        OptionalDouble average = calculateAverageMark(safeList);

        String highestDisplay = highest.isPresent() ? String.valueOf(highest.getAsInt()) : "N/A";
        double averageValue = average.orElse(0.0);
        double passRate = totalCount > 0 ? (passedCount * 100.0) / totalCount : 0.0;

        String performanceSummary;
        if (totalCount == 0) {
            performanceSummary = "No student records available for evaluation.";
        } else if (passRate >= 75.0) {
            performanceSummary = String.format("Strong overall performance (%.1f%% pass rate).", passRate);
        } else if (passRate >= 50.0) {
            performanceSummary = String.format("Moderate overall performance (%.1f%% pass rate).", passRate);
        } else {
            performanceSummary = String.format("Needs improvement (%.1f%% pass rate).", passRate);
        }

        String gradeDetails = safeList.isEmpty()
                ? "  No student records available."
                : safeList.stream()
                        .map(s -> String.format("  ID: %-3d | %-16s | Marks: %3d | Grade: %s",
                                s.id(), s.name(), s.marks(), calculateGrade(s.marks())))
                        .collect(Collectors.joining(System.lineSeparator()));

        return """
                +----------------------------------------------------------+
                |  Part A (Assignments 1 & 2): Student Performance Report  |
                +----------------------------------------------------------+
                |  Total Students        : %-31d |
                |  Passed Students (>=50): %-31d |
                |  Failed Students (< 50): %-31d |
                |  Highest Mark (All)    : %-31s |
                |  Average Mark (All)    : %-31.2f |
                +----------------------------------------------------------+
                |  Summary: %-46s |
                +----------------------------------------------------------+
                Student Grade Details:
                %s
                """.formatted(totalCount, passedCount, failedCount, highestDisplay, averageValue,
                performanceSummary, gradeDetails);
    }
}
