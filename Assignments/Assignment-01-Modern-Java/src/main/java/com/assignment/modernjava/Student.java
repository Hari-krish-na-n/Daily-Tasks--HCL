package com.assignment.modernjava;

/**
 * Immutable Student record demonstrating Java 16+ records (configured on Java 21).
 *
 * A record automatically generates:
 * - Private final fields (id, name, marks)
 * - Public accessor methods: id(), name(), marks()
 * - equals(), hashCode(), and toString()
 *
 * The compact constructor validates all fields before assignment.
 */
public record Student(int id, String name, int marks) {

    public Student {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive. Given: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be null or blank.");
        }
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100. Given: " + marks);
        }
        name = name.trim();
    }
}
