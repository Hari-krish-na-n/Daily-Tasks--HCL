package student;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Part A Assignments 1 & 2 - Student Management Tests")
public class StudentModuleTest {

    private StudentService service;
    private List<Student> students;

    @BeforeEach
    void setUp() {
        service = new StudentService();
        students = StudentData.getSampleStudents();
    }

    @Test
    @DisplayName("At least 10 students are stored with unique IDs and mixed pass/fail marks")
    void testSampleStudentsStored() {
        assertTrue(students.size() >= 10);
        assertEquals(12, students.size());

        Set<Integer> ids = new HashSet<>();
        for (Student s : students) {
            assertTrue(ids.add(s.id()), "Duplicate student ID found: " + s.id());
        }
        assertTrue(students.stream().anyMatch(s -> s.marks() >= 50));
        assertTrue(students.stream().anyMatch(s -> s.marks() < 50));
    }

    @Test
    @DisplayName("Predicate filters marks >= 50, Function formats, Consumer prints passed students")
    void testPredicateFunctionConsumer() {
        assertTrue(StudentService.PASSED_STUDENT.test(new Student(1, "PassBoundary", 50)));
        assertFalse(StudentService.PASSED_STUDENT.test(new Student(2, "FailBoundary", 49)));

        String formatted = StudentService.TO_DISPLAY_STRING.apply(new Student(101, "Aarav Sharma", 95));
        assertTrue(formatted.contains("101"));
        assertTrue(formatted.contains("Aarav Sharma"));
        assertTrue(formatted.contains("95"));

        List<String> printedLines = new ArrayList<>();
        service.printPassedStudents(students, printedLines::add);

        assertEquals(9, printedLines.size());
        assertTrue(printedLines.stream().anyMatch(line -> line.contains("Sneha Iyer")));
        assertFalse(printedLines.stream().anyMatch(line -> line.contains("Vikram Das")));
    }

    @Test
    @DisplayName("Streams calculate exact passed count, highest mark, and average mark")
    void testStreamStatistics() {
        // Marks sum: 95+84+76+65+54+50+48+39+91+80+60+28 = 770, avg = 770/12 = 64.1666...
        assertEquals(9L, service.countPassedStudents(students));
        assertEquals(95, service.findHighestMark(students).orElseThrow());
        assertEquals(770.0 / 12.0, service.calculateAverageMark(students).orElseThrow(), 0.0001);
    }

    @Test
    @DisplayName("Optional search safely handles existing and missing student IDs")
    void testOptionalSearch() {
        Optional<Student> found = service.findStudentById(students, 105);
        assertTrue(found.isPresent());
        assertEquals("Rohan Verma", found.orElseThrow().name());

        Optional<Student> missing = service.findStudentById(students, 999);
        assertTrue(missing.isEmpty());
        assertNull(missing.orElse(null));
    }

    @Test
    @DisplayName("Switch expression maps all six grade categories and rejects marks outside 0-100")
    void testGradeCalculatorAllBoundaries() {
        assertEquals("A", GradeCalculator.calculateGrade(100));
        assertEquals("A", GradeCalculator.calculateGrade(90));
        assertEquals("B", GradeCalculator.calculateGrade(89));
        assertEquals("B", GradeCalculator.calculateGrade(80));
        assertEquals("C", GradeCalculator.calculateGrade(79));
        assertEquals("C", GradeCalculator.calculateGrade(70));
        assertEquals("D", GradeCalculator.calculateGrade(69));
        assertEquals("D", GradeCalculator.calculateGrade(60));
        assertEquals("E", GradeCalculator.calculateGrade(59));
        assertEquals("E", GradeCalculator.calculateGrade(50));
        assertEquals("F", GradeCalculator.calculateGrade(49));
        assertEquals("F", GradeCalculator.calculateGrade(0));

        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.calculateGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> GradeCalculator.calculateGrade(101));
    }

    @Test
    @DisplayName("Text Block report includes required statistics and student grade details")
    void testTextBlockReport() {
        String report = service.buildTextBlockReport(students);
        assertTrue(report.contains("STUDENT MANAGEMENT & ANALYTICS REPORT"));
        assertTrue(report.contains("Total Students   : 12"));
        assertTrue(report.contains("Passed (>= 50)   : 9"));
        assertTrue(report.contains("Failed (< 50)    : 3"));
        assertTrue(report.contains("Highest Mark     : 95"));
        assertTrue(report.contains("Average Mark     : 64.17"));
        assertTrue(report.contains("Aarav Sharma"));
        assertTrue(report.contains("Grade: A"));
        assertTrue(report.contains("Grade: F"));
    }

    @Test
    @DisplayName("Empty collections are handled safely across all service methods")
    void testEmptyCollectionSafety() {
        List<Student> empty = List.of();
        assertEquals(0L, service.countPassedStudents(empty));
        assertTrue(service.findHighestMark(empty).isEmpty());
        assertTrue(service.calculateAverageMark(empty).isEmpty());
        assertTrue(service.findStudentById(empty, 101).isEmpty());

        String emptyReport = service.buildTextBlockReport(empty);
        assertTrue(emptyReport.contains("Total Students   : 0"));
        assertTrue(emptyReport.contains("Highest Mark     : N/A"));
    }
}
