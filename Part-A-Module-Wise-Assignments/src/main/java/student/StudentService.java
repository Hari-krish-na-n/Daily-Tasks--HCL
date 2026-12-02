package student;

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
 * Service class implementing Assignment 1 (Predicate, Function, Consumer)
 * and Assignment 2 (Streams API, Optional, and Text Block reporting).
 */
public class StudentService {

    public static final int PASSING_MARKS = 50;

    /**
     * Predicate<Student>: tests a condition on a Student object and returns true/false.
     * Here it checks whether the student scored 50 or above.
     */
    public static final Predicate<Student> PASSED_STUDENT = student -> student.marks() >= PASSING_MARKS;

    /**
     * Function<Student, String>: transforms a Student object into a readable String.
     */
    public static final Function<Student, String> TO_DISPLAY_STRING = student ->
            String.format("ID: %-3d | Name: %-16s | Marks: %3d",
                    student.id(), student.name(), student.marks());

    /**
     * Consumer<String>: accepts a formatted String and performs a print action (returns void).
     */
    public static final Consumer<String> PRINT_STUDENT = details -> System.out.println("  " + details);

    /**
     * Assignment 1 Pipeline:
     * Students -> Predicate filter -> Function conversion -> Consumer printing.
     */
    public void printPassedStudents(List<Student> students, Consumer<String> printer) {
        if (students == null || printer == null) {
            return;
        }
        students.stream()
                .filter(Objects::nonNull)
                .filter(PASSED_STUDENT)
                .map(TO_DISPLAY_STRING)
                .forEach(printer);
    }

    /**
     * Assignment 2 - Task 1: Counts students who scored 50 or above using Streams.
     */
    public long countPassedStudents(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0L;
        }
        return students.stream()
                .filter(Objects::nonNull)
                .filter(PASSED_STUDENT)
                .count();
    }

    /**
     * Assignment 2 - Task 1: Finds the highest mark across all students using mapToInt() + max().
     */
    public OptionalInt findHighestMark(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalInt.empty();
        }
        return students.stream()
                .filter(Objects::nonNull)
                .mapToInt(Student::marks)
                .max();
    }

    /**
     * Assignment 2 - Task 1: Calculates the average mark of all students using mapToInt() + average().
     */
    public OptionalDouble calculateAverageMark(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalDouble.empty();
        }
        return students.stream()
                .filter(Objects::nonNull)
                .mapToInt(Student::marks)
                .average();
    }

    /**
     * Assignment 2 - Task 2: Searches for a student by ID and returns Optional<Student>.
     * Returning Optional makes a missing result explicit and prevents unsafe null dereferencing.
     */
    public Optional<Student> findStudentById(List<Student> students, int studentId) {
        if (students == null || studentId <= 0) {
            return Optional.empty();
        }
        return students.stream()
                .filter(Objects::nonNull)
                .filter(student -> student.id() == studentId)
                .findFirst();
    }

    /**
     * Assignment 2 - Task 3: Builds a formatted report using Java Text Blocks (""").
     */
    public String buildTextBlockReport(List<Student> students) {
        List<Student> safeList = (students == null)
                ? List.of()
                : students.stream().filter(Objects::nonNull).toList();

        int totalStudents = safeList.size();
        long passedCount = countPassedStudents(safeList);
        long failedCount = totalStudents - passedCount;
        OptionalInt highestMark = findHighestMark(safeList);
        OptionalDouble averageMark = calculateAverageMark(safeList);

        String highestText = highestMark.isPresent() ? String.valueOf(highestMark.getAsInt()) : "N/A";
        double averageValue = averageMark.orElse(0.0);

        String gradeDetails = safeList.isEmpty()
                ? "  No student records available."
                : safeList.stream()
                        .map(s -> String.format("  ID: %-3d | %-16s | Marks: %3d | Grade: %s",
                                s.id(), s.name(), s.marks(), GradeCalculator.calculateGrade(s.marks())))
                        .collect(Collectors.joining(System.lineSeparator()));

        return """
                =================================================================
                          STUDENT MANAGEMENT & ANALYTICS REPORT
                =================================================================
                Total Students   : %d
                Passed (>= 50)   : %d
                Failed (< 50)    : %d
                Highest Mark     : %s
                Average Mark     : %.2f
                -----------------------------------------------------------------
                Student Grade Details:
                %s
                =================================================================
                """.formatted(totalStudents, passedCount, failedCount, highestText, averageValue, gradeDetails);
    }
}
