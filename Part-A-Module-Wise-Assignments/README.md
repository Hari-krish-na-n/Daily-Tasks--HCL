# Part A — Module-Wise Assignments (Assignments 1 & 2)

**Author:** Hari Krishnan  
**Program:** HCL Java Training  
**Folder:** `Part-A-Module-Wise-Assignments`  
**Java Compatibility:** Configured for Maven Compiler Release **21** (requires Java 17+ for Records, Text Blocks, and Switch Expressions; executed on JDK 27)

---

## Objective

Build a clean, beginner-friendly **Student Management & Analytics** application demonstrating:
- **Assignment 1 (Functional Interfaces & Collections):** Storing 12 `Student` records in an `ArrayList`, then filtering (`Predicate`), formatting (`Function`), and printing (`Consumer`) passing students.
- **Assignment 2 (Modern Java 8–21):** Computing statistics via the **Streams API**, handling searches safely with **`Optional`**, generating a formatted report with **Text Blocks (`"""`)**, and mapping marks to grades using **Switch Expressions**.

---

## Java Concepts Used

- **Java Record (`Student`):** Concise immutable data carrier (`id`, `name`, `marks`) with validation in a compact constructor.
- **Collections (`ArrayList<Student>`):** Stores 12 deterministic student records with unique IDs.
- **Functional Interfaces (`java.util.function`):** `Predicate<Student>`, `Function<Student, String>`, and `Consumer<String>`.
- **Streams API (`java.util.stream`):** `filter()`, `map()`, `mapToInt()`, `count()`, `max()`, `average()`, and `collect(Collectors.joining(...))`.
- **`Optional<Student>`:** Null-safe search using `ifPresentOrElse()`, `map()`, and `orElse()`.
- **Text Blocks (`"""`):** Clean multi-line report formatting without manual `\n` concatenation.
- **Switch Expressions (`->`):** Concise, fall-through-free grade mapping (`A` through `F`).

---

## Project Structure

```text
Part-A-Module-Wise-Assignments/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── student/
    │           ├── Student.java          # Student record with 0-100 marks validation
    │           ├── StudentData.java      # Sample ArrayList of 12 Student records
    │           ├── GradeCalculator.java  # Switch expression mark-to-grade mapper
    │           ├── StudentService.java   # Functional interfaces, Streams, Optional, Text Block report
    │           └── StudentApp.java       # Main runnable demonstration
    └── test/
        └── java/
            └── student/
                └── StudentModuleTest.java # 7 JUnit 5 tests verifying all requirements
```

---

## Concept Explanations (Trainer Review Guide)

### 1. `Predicate`, `Function`, and `Consumer`
In [`StudentService.java`](src/main/java/student/StudentService.java):
- **`Predicate<Student>`** tests a condition and returns `true` or `false`:
  ```java
  Predicate<Student> PASSED_STUDENT = student -> student.marks() >= 50;
  ```
- **`Function<Student, String>`** transforms one object into another type (a `Student` into a formatted display string):
  ```java
  Function<Student, String> TO_DISPLAY_STRING = student ->
      String.format("ID: %-3d | Name: %-16s | Marks: %3d", student.id(), student.name(), student.marks());
  ```
- **`Consumer<String>`** accepts a value and performs an action (`System.out.println`) without returning a result:
  ```java
  Consumer<String> PRINT_STUDENT = details -> System.out.println("  " + details);
  ```
- Together in `printPassedStudents()`:
  `Students` → `filter(PASSED_STUDENT)` → `map(TO_DISPLAY_STRING)` → `forEach(PRINT_STUDENT)`.

### 2. Stream API Operations
- **`filter(PASSED_STUDENT)`** keeps only students scoring `>= 50`.
- **`count()`** counts how many students passed (`9`).
- **`mapToInt(Student::marks)`** converts `Stream<Student>` into a primitive `IntStream` of marks.
- **`max()`** returns `OptionalInt` with the highest mark (`95`), safely returning empty if the list is empty.
- **`average()`** returns `OptionalDouble` with the average of all 12 students (`64.17`), safely returning empty if the list is empty.

### 3. `Optional` and Safe Searching
`findStudentById(students, studentId)` returns `Optional<Student>` instead of `null`:
```java
service.findStudentById(students, 105).ifPresentOrElse(
    student -> System.out.println("Found: " + student),
    () -> System.out.println("Student not found")
);
```
Why `Optional` helps: returning `null` forces callers to remember manual `if (x != null)` checks everywhere and causes `NullPointerException` if forgotten. `Optional` makes absence explicit in the return type and provides safe methods like `ifPresentOrElse()` and `orElse()` without ever calling an unchecked `.get()`.

### 4. Text Blocks (`"""`)
In `buildTextBlockReport()`, Java Text Blocks (`""" ... """`) let us write multi-line formatted strings naturally with `.formatted(...)`, avoiding ugly `"..." + "\n" + "..."` concatenation while preserving alignment.

### 5. Switch Expressions
In [`GradeCalculator.java`](src/main/java/student/GradeCalculator.java), `calculateGrade(int marks)` validates that `marks` is within `0–100` and uses a Java **switch expression** on `marks / 10`:
```java
return switch (marks / 10) {
    case 10, 9 -> "A"; // 90-100
    case 8     -> "B"; // 80-89
    case 7     -> "C"; // 70-79
    case 6     -> "D"; // 60-69
    case 5     -> "E"; // 50-59
    default    -> "F"; // 0-49 (Below 50)
};
```
Arrow syntax (`->`) returns a value directly and eliminates `break` fall-through bugs.

---

## How to Compile, Test, and Run

From inside `Part-A-Module-Wise-Assignments`:

```bash
# 1. Run unit tests and compile
mvn clean test

# 2. Package executable JAR
mvn package

# 3. Run the application
java -jar target/part-a-module-wise-assignments-1.0-SNAPSHOT.jar
```

Or run directly from compiled classes:
```bash
java -cp target/classes student.StudentApp
```

---

## Actual Sample Console Output

```text
=================================================================
  HCL PART A - ASSIGNMENTS 1 & 2: STUDENT MANAGEMENT SYSTEM
=================================================================
Total students stored: 12

--- Assignment 1: Passed Students (Predicate -> Function -> Consumer) ---
  ID: 101 | Name: Aarav Sharma     | Marks:  95
  ID: 102 | Name: Diya Nair        | Marks:  84
  ID: 103 | Name: Karthik Rao      | Marks:  76
  ID: 104 | Name: Meera Krishnan   | Marks:  65
  ID: 105 | Name: Rohan Verma      | Marks:  54
  ID: 106 | Name: Sneha Iyer       | Marks:  50
  ID: 109 | Name: Arjun Menon      | Marks:  91
  ID: 110 | Name: Neha Gupta       | Marks:  80
  ID: 111 | Name: Siddharth Joshi  | Marks:  60

--- Assignment 2 (Task 1): Stream API Statistics ---
  Passed Students (>= 50): 9
  Highest Mark (All):      95
  Average Mark (All):      64.17

--- Assignment 2 (Task 2): Optional Student Search ---
  [FOUND] ID 105 -> ID: 105 | Name: Rohan Verma      | Marks:  54
  [NOT FOUND] Student ID 999 does not exist (handled safely via Optional).

--- Assignment 2 (Task 4): Switch Expression Grade Mapping ---
  Marks:  95 -> Grade: A
  Marks:  84 -> Grade: B
  Marks:  76 -> Grade: C
  Marks:  65 -> Grade: D
  Marks:  50 -> Grade: E
  Marks:  39 -> Grade: F
  Validation check for mark 105: Invalid marks: 105. Marks must be between 0 and 100.

--- Assignment 2 (Task 3): Text Block Report ---
=================================================================
          STUDENT MANAGEMENT & ANALYTICS REPORT
=================================================================
Total Students   : 12
Passed (>= 50)   : 9
Failed (< 50)    : 3
Highest Mark     : 95
Average Mark     : 64.17
-----------------------------------------------------------------
Student Grade Details:
  ID: 101 | Aarav Sharma     | Marks:  95 | Grade: A
  ID: 102 | Diya Nair        | Marks:  84 | Grade: B
  ID: 103 | Karthik Rao      | Marks:  76 | Grade: C
  ID: 104 | Meera Krishnan   | Marks:  65 | Grade: D
  ID: 105 | Rohan Verma      | Marks:  54 | Grade: E
  ID: 106 | Sneha Iyer       | Marks:  50 | Grade: E
  ID: 107 | Vikram Das       | Marks:  48 | Grade: F
  ID: 108 | Pooja Patel      | Marks:  39 | Grade: F
  ID: 109 | Arjun Menon      | Marks:  91 | Grade: A
  ID: 110 | Neha Gupta       | Marks:  80 | Grade: B
  ID: 111 | Siddharth Joshi  | Marks:  60 | Grade: D
  ID: 112 | Kavya Reddy      | Marks:  28 | Grade: F
=================================================================
```
