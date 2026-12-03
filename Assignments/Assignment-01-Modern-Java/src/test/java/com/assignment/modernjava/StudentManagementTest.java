package com.assignment.modernjava;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Assignment 1 - Modern Java (8-21) StudentManagement Tests")
public class StudentManagementTest {

    private List<Student> students;

    @BeforeEach
    void setUp() {
        students = StudentManagement.createSampleStudents();
    }

    @Test
    @DisplayName("At least ten student records are created")
    void testAtLeastTenStudentsCreated() {
        assertTrue(students.size() >= 10, "Should have at least 10 students");
        assertEquals(12, students.size());
    }

    @Test
    @DisplayName("Student record validates ID, name, and marks range (0-100)")
    void testStudentValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Student(0, "Valid", 75));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "   ", 75));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, null, 75));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Valid", -1));
        assertThrows(IllegalArgumentException.class, () -> new Student(1, "Valid", 101));

        Student boundaryZero = new Student(1, "  Alice  ", 0);
        Student boundaryHundred = new Student(2, "Bob", 100);
        assertEquals("Alice", boundaryZero.name());
        assertEquals(0, boundaryZero.marks());
        assertEquals(100, boundaryHundred.marks());
    }

    @Test
    @DisplayName("Predicate treats 50 as passed and below 50 as failed")
    void testPassedPredicateBoundary() {
        Student exactPass = new Student(201, "ExactPass", 50);
        Student justFail = new Student(202, "JustFail", 49);

        assertTrue(StudentManagement.PASSED_STUDENT.test(exactPass));
        assertFalse(StudentManagement.PASSED_STUDENT.test(justFail));
    }

    @Test
    @DisplayName("Function formats student details and Consumer prints only passed students")
    void testFunctionAndConsumerPipeline() {
        Student sample = new Student(101, "Aarav Sharma", 96);
        String formatted = StudentManagement.STUDENT_FORMATTER.apply(sample);
        assertTrue(formatted.contains("101"));
        assertTrue(formatted.contains("Aarav Sharma"));
        assertTrue(formatted.contains("96"));

        List<String> printedLines = new ArrayList<>();
        StudentManagement.printPassedStudents(students, printedLines::add);

        assertEquals(9, printedLines.size());
        assertTrue(printedLines.stream().anyMatch(line -> line.contains("Sneha Iyer") && line.contains("50")));
        assertFalse(printedLines.stream().anyMatch(line -> line.contains("Vikram Das")));
        assertFalse(printedLines.stream().anyMatch(line -> line.contains("Pooja Patel")));
    }

    @Test
    @DisplayName("Streams calculate exact passed count, highest mark, and average mark")
    void testStreamStatistics() {
        // Sample marks: 96, 85, 74, 63, 55, 50, 48, 32, 90, 80, 60, 42 -> sum = 775, avg = 64.5833..., passed = 9
        assertEquals(9L, StudentManagement.countPassedStudents(students));
        assertEquals(96, StudentManagement.findHighestMark(students).orElseThrow());
        assertEquals(775.0 / 12.0, StudentManagement.calculateAverageMark(students).orElseThrow(), 0.0001);
    }

    @Test
    @DisplayName("Optional search returns present for existing ID and empty for missing ID")
    void testOptionalStudentSearch() {
        Optional<Student> found = StudentManagement.findStudentById(students, 104);
        assertTrue(found.isPresent());
        assertEquals("Meera Krishnan", found.orElseThrow().name());

        Optional<Student> missing = StudentManagement.findStudentById(students, 999);
        assertTrue(missing.isEmpty());
        assertNull(missing.orElse(null));
    }

    @Test
    @DisplayName("Switch expression maps every grade boundary accurately")
    void testSwitchExpressionAllGradeBoundaries() {
        assertEquals("A", StudentManagement.calculateGrade(100));
        assertEquals("A", StudentManagement.calculateGrade(90));
        assertEquals("B", StudentManagement.calculateGrade(89));
        assertEquals("B", StudentManagement.calculateGrade(80));
        assertEquals("C", StudentManagement.calculateGrade(79));
        assertEquals("C", StudentManagement.calculateGrade(70));
        assertEquals("D", StudentManagement.calculateGrade(69));
        assertEquals("D", StudentManagement.calculateGrade(60));
        assertEquals("E", StudentManagement.calculateGrade(59));
        assertEquals("E", StudentManagement.calculateGrade(50));
        assertEquals("F", StudentManagement.calculateGrade(49));
        assertEquals("F", StudentManagement.calculateGrade(0));

        assertThrows(IllegalArgumentException.class, () -> StudentManagement.calculateGrade(-5));
        assertThrows(IllegalArgumentException.class, () -> StudentManagement.calculateGrade(105));
    }

    @Test
    @DisplayName("Text-block report contains title and accurate statistics")
    void testTextBlockReport() {
        String report = StudentManagement.buildStudentReport(students);
        assertTrue(report.contains("Part A (Assignments 1 & 2): Student Performance Report"));
        assertTrue(report.contains("Total Students        : 12"));
        assertTrue(report.contains("Passed Students (>=50): 9"));
        assertTrue(report.contains("Failed Students (< 50): 3"));
        assertTrue(report.contains("Highest Mark (All)    : 96"));
        assertTrue(report.contains("Average Mark (All)    : 64.58"));
        assertTrue(report.contains("75.0% pass rate"));
        assertTrue(report.contains("Student Grade Details:"));
        assertTrue(report.contains("Grade: A"));
        assertTrue(report.contains("Grade: F"));
    }

    @Test
    @DisplayName("Empty collections are handled safely without exceptions")
    void testEmptyCollectionSafety() {
        List<Student> empty = List.of();
        List<String> printed = new ArrayList<>();

        StudentManagement.printPassedStudents(empty, printed::add);
        assertTrue(printed.isEmpty());
        assertEquals(0L, StudentManagement.countPassedStudents(empty));
        assertTrue(StudentManagement.findHighestMark(empty).isEmpty());
        assertTrue(StudentManagement.calculateAverageMark(empty).isEmpty());
        assertTrue(StudentManagement.findStudentById(empty, 101).isEmpty());

        String emptyReport = StudentManagement.buildStudentReport(empty);
        assertTrue(emptyReport.contains("N/A"));
        assertTrue(emptyReport.contains("No student records available"));
    }
}
