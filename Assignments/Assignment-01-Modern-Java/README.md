# Assignment 1 — Modern Java (8–21): Student Management

**Author:** Hari Krishnan  
**Program:** HCL Core Java Training  
**Folder:** `Assignments/Assignment-01-Modern-Java`  
**Java Version:** Java 21

---

## Objective

Demonstrate key Modern Java features (Java 8 through Java 21) in a clean, beginner-friendly **Student Management** program:
- **Java `record`** (`Student`)
- **Built-in Functional Interfaces** (`Predicate`, `Function`, `Consumer`)
- **Streams API** (`filter`, `mapToInt`, `count`, `max`, `average`)
- **`Optional`** for null-safe lookups
- **Text Blocks (`"""`)** for readable multi-line reports
- **Switch Expressions** for mark-to-grade mapping

---

## Submission Artifacts

- **Source Code:** [Student.java](src/main/java/com/assignment/modernjava/Student.java), [StudentManagement.java](src/main/java/com/assignment/modernjava/StudentManagement.java), [StudentManagementTest.java](src/test/java/com/assignment/modernjava/StudentManagementTest.java)
- **Sample Output:** [results/sample-output.txt](results/sample-output.txt)
- **One-Page Explanation:** [docs/ONE_PAGE_EXPLANATION.md](docs/ONE_PAGE_EXPLANATION.md)

---

## Concepts Explained Simply (Reviewer Guide)

### 1. `Student` Record ([Student.java](src/main/java/com/assignment/modernjava/Student.java))
Instead of writing boilerplate private fields, getters, `equals()`, `hashCode()`, and `toString()`, Java 16+ provides **`record`**:
```java
public record Student(int id, String name, int marks) { ... }
```
- Accessors are `student.id()`, `student.name()`, and `student.marks()`.
- A **compact constructor** validates that `id > 0`, `name` is non-blank, and `marks` is within `0–100`.
- `StudentManagement` seeds **12 realistic students** spanning marks from `32` to `96` (including exact boundaries like `50`, `60`, `80`, `90`).

### 2. Built-in Functional Interfaces (`java.util.function`)
- **`Predicate<Student>` (`PASSED_STUDENT`):** Tests a condition and returns `boolean`:
  ```java
  Predicate<Student> PASSED_STUDENT = student -> student.marks() >= 50;
  ```
- **`Function<Student, String>` (`STUDENT_FORMATTER`):** Transforms a `Student` into a formatted display string containing ID, name, and marks.
- **`Consumer<String>` (`CONSOLE_PRINTER`):** Accepts a formatted string and prints it (`void`), performing an action without returning a value.
- All three are chained in `printPassedStudents()`: filter with `Predicate` → transform with `Function` → print with `Consumer`, with zero duplicated logic.

### 3. Streams API Statistics
In [`StudentManagement`](src/main/java/com/assignment/modernjava/StudentManagement.java):
- **Passed student count:** `students.stream().filter(PASSED_STUDENT).count()` → `9`
- **Highest mark (all 12 students):** `students.stream().mapToInt(Student::marks).max()` → `96`
- **Average mark (all 12 students):** `students.stream().mapToInt(Student::marks).average()` → `64.58`
- **Safety:** Null or empty lists return `0` / `OptionalInt.empty()` / `OptionalDouble.empty()` cleanly, and no external mutable variables are modified inside streams. *(Note: Highest mark and average mark are calculated across **all** students in the collection, not only passed students.)*

### 4. `Optional<Student>` & Safe Searching
`findStudentById(students, id)` returns `Optional<Student>` instead of returning `null`.
- **Why `Optional`?** Returning `null` forces callers to remember null checks everywhere and risks `NullPointerException`. `Optional` makes absence explicit in the method signature and provides safe methods like `ifPresentOrElse(...)`, `map(...)`, and `orElse(...)`—never calling `.get()` without checking `isPresent()`.

### 5. Java Text Blocks (`"""`)
`buildStudentReport()` uses a Java 15+ **text block** (`""" ... """`) with `.formatted(...)` to build an aligned multi-line summary box without messy `\n` concatenation or escaped quotes.

### 6. Switch Expression & Grading Scale
`calculateGrade(int marks)` uses a Java 14+ **switch expression** (`->` arrow syntax, no `break` fall-through bugs) switching on `marks / 10`:

| Marks Range | `marks / 10` Case | Grade |
|---|---|---|
| `90–100` | `10, 9` | **A** |
| `80–89` | `8` | **B** |
| `70–79` | `7` | **C** |
| `60–69` | `6` | **D** |
| `50–59` | `5` | **E** |
| `0–49` (Below 50) | `default` | **F** |

---

## How to Compile, Test, and Run

```bash
cd Assignments/Assignment-01-Modern-Java

# Run all 9 JUnit 5 unit tests
mvn clean test

# Build executable JAR
mvn package

# Run the assignment application
java -jar target/assignment-01-modern-java-1.0-SNAPSHOT.jar
```

Or run directly from compiled classes:
```bash
java -cp target/classes com.assignment.modernjava.StudentManagement
```

---

## Actual Console Output

Saved in [results/sample-output.txt](results/sample-output.txt):

```text
=================================================================
       HCL ASSIGNMENT 1: MODERN JAVA (8-21) - STUDENT MANAGER
=================================================================

1. All Registered Students (12):
  ID: 101 | Name: Aarav Sharma       | Marks:  96
  ID: 102 | Name: Diya Nair          | Marks:  85
  ID: 103 | Name: Karthik Rao        | Marks:  74
  ID: 104 | Name: Meera Krishnan     | Marks:  63
  ID: 105 | Name: Rohan Verma        | Marks:  55
  ID: 106 | Name: Sneha Iyer         | Marks:  50
  ID: 107 | Name: Vikram Das         | Marks:  48
  ID: 108 | Name: Pooja Patel        | Marks:  32
  ID: 109 | Name: Arjun Menon        | Marks:  90
  ID: 110 | Name: Neha Gupta         | Marks:  80
  ID: 111 | Name: Siddharth Joshi    | Marks:  60
  ID: 112 | Name: Kavya Reddy        | Marks:  42

2. Passed Students (Marks >= 50) [Predicate -> Function -> Consumer]:
  ID: 101 | Name: Aarav Sharma       | Marks:  96
  ID: 102 | Name: Diya Nair          | Marks:  85
  ID: 103 | Name: Karthik Rao        | Marks:  74
  ID: 104 | Name: Meera Krishnan     | Marks:  63
  ID: 105 | Name: Rohan Verma        | Marks:  55
  ID: 106 | Name: Sneha Iyer         | Marks:  50
  ID: 109 | Name: Arjun Menon        | Marks:  90
  ID: 110 | Name: Neha Gupta         | Marks:  80
  ID: 111 | Name: Siddharth Joshi    | Marks:  60

3. Stream Statistics (Calculated across ALL 12 students):
  Passed Student Count (marks >= 50): 9
  Highest Mark (all students):        96
  Average Mark (all students):        64.58

4. Optional Student Search by ID:
  Found ID 104: ID: 104 | Name: Meera Krishnan     | Marks:  63
  Search ID 999: Student ID 999 not found (handled safely without null checks).

5. Formatted Student Performance Report (Text Block):
+----------------------------------------------------------+
|  Part A (Assignments 1 & 2): Student Performance Report  |
+----------------------------------------------------------+
|  Total Students        : 12                              |
|  Passed Students (>=50): 9                               |
|  Failed Students (< 50): 3                               |
|  Highest Mark (All)    : 96                              |
|  Average Mark (All)    : 64.58                           |
+----------------------------------------------------------+
|  Summary: Strong overall performance (75.0% pass rate).  |
+----------------------------------------------------------+
Student Grade Details:
  ID: 101 | Aarav Sharma     | Marks:  96 | Grade: A
  ID: 102 | Diya Nair        | Marks:  85 | Grade: B
  ID: 103 | Karthik Rao      | Marks:  74 | Grade: C
  ID: 104 | Meera Krishnan   | Marks:  63 | Grade: D
  ID: 105 | Rohan Verma      | Marks:  55 | Grade: E
  ID: 106 | Sneha Iyer       | Marks:  50 | Grade: E
  ID: 107 | Vikram Das       | Marks:  48 | Grade: F
  ID: 108 | Pooja Patel      | Marks:  32 | Grade: F
  ID: 109 | Arjun Menon      | Marks:  90 | Grade: A
  ID: 110 | Neha Gupta       | Marks:  80 | Grade: B
  ID: 111 | Siddharth Joshi  | Marks:  60 | Grade: D
  ID: 112 | Kavya Reddy      | Marks:  42 | Grade: F

6. Student Grades (Switch Expression):
  ID: 101 | Name: Aarav Sharma       | Marks:  96 | Grade: A
  ID: 102 | Name: Diya Nair          | Marks:  85 | Grade: B
  ID: 103 | Name: Karthik Rao        | Marks:  74 | Grade: C
  ID: 104 | Name: Meera Krishnan     | Marks:  63 | Grade: D
  ID: 105 | Name: Rohan Verma        | Marks:  55 | Grade: E
  ID: 106 | Name: Sneha Iyer         | Marks:  50 | Grade: E
  ID: 107 | Name: Vikram Das         | Marks:  48 | Grade: F
  ID: 108 | Name: Pooja Patel        | Marks:  32 | Grade: F
  ID: 109 | Name: Arjun Menon        | Marks:  90 | Grade: A
  ID: 110 | Name: Neha Gupta         | Marks:  80 | Grade: B
  ID: 111 | Name: Siddharth Joshi    | Marks:  60 | Grade: D
  ID: 112 | Name: Kavya Reddy        | Marks:  42 | Grade: F
```
