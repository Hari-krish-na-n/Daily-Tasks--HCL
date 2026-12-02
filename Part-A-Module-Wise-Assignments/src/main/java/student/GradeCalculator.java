package student;

/**
 * Maps student marks (0-100) to letter grades using a Java Switch Expression.
 */
public class GradeCalculator {

    private GradeCalculator() {
        // Utility class
    }

    /**
     * Converts numeric marks (0-100) into a grade (A to F) using a switch expression.
     *
     * Grade Scale:
     * - 90 to 100 : A
     * - 80 to 89  : B
     * - 70 to 79  : C
     * - 60 to 69  : D
     * - 50 to 59  : E
     * - Below 50  : F
     *
     * Because Java integer switches match discrete constants rather than "90..100",
     * dividing marks by 10 (marks / 10) cleanly groups each 10-mark band.
     */
    public static String calculateGrade(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Invalid marks: " + marks + ". Marks must be between 0 and 100.");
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
}
