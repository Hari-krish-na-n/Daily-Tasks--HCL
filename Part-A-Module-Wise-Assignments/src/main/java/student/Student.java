package student;

/**
 * Immutable Student record representing a student's ID, name, and marks.
 *
 * A Java record (introduced in Java 16) automatically generates:
 * - Private final fields (id, name, marks)
 * - Public accessor methods: id(), name(), marks()
 * - equals(), hashCode(), and toString()
 */
public record Student(int id, String name, int marks) {

    /**
     * Compact constructor validating fields before creating the record.
     */
    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive. Given: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100. Given: " + marks);
        }
        name = name.trim();
    }
}
