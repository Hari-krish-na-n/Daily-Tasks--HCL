package student;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides sample student records stored in an ArrayList.
 * Includes students scoring 50 or above and below 50 with unique IDs.
 */
public class StudentData {

    private StudentData() {
        // Utility class
    }

    /**
     * Creates and returns 12 realistic Student objects in an ArrayList.
     */
    public static List<Student> getSampleStudents() {
        List<Student> students = new ArrayList<>();
        students.add(new Student(101, "Aarav Sharma", 95));
        students.add(new Student(102, "Diya Nair", 84));
        students.add(new Student(103, "Karthik Rao", 76));
        students.add(new Student(104, "Meera Krishnan", 65));
        students.add(new Student(105, "Rohan Verma", 54));
        students.add(new Student(106, "Sneha Iyer", 50));   // Exact passing boundary
        students.add(new Student(107, "Vikram Das", 48));   // Just below passing
        students.add(new Student(108, "Pooja Patel", 39));
        students.add(new Student(109, "Arjun Menon", 91));
        students.add(new Student(110, "Neha Gupta", 80));
        students.add(new Student(111, "Siddharth Joshi", 60));
        students.add(new Student(112, "Kavya Reddy", 28));
        return students;
    }
}
