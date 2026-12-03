# One-Page Explanation: Functional Interfaces, Streams API & Modern Java (8–21)

**Module:** `Assignments/Assignment-01-Modern-Java`  
**Covers:** Part A — Assignment 1 (Functional Interfaces & Collections) and Assignment 2 (Modern Java 8–21)

---

## 1. Functional Interfaces (`java.util.function`)

A **functional interface** has exactly one abstract method (SAM), allowing its behavior to be written concisely using lambda expressions or method references. In [`StudentManagement.java`](../src/main/java/com/assignment/modernjava/StudentManagement.java), three core interfaces work together in a single pipeline (`printPassedStudents`):

1. **`Predicate<Student>` (`PASSED_STUDENT`)** — *Condition / Filtering*  
   - **Signature:** `boolean test(Student s)`  
   - **Implementation:** `student -> student.marks() >= 50`  
   - **Role:** Decides which students qualify as passed (`9` out of `12` students in our sample dataset, including exact boundary `50`, while excluding `< 50`).

2. **`Function<Student, String>` (`STUDENT_FORMATTER`)** — *Transformation*  
   - **Signature:** `String apply(Student s)`  
   - **Implementation:** Formats `student.id()`, `student.name()`, and `student.marks()` into an aligned display string (`ID: 101 | Name: Aarav Sharma       | Marks:  96`).  
   - **Role:** Converts each domain record into presentation text without mutating the `Student` record.

3. **`Consumer<String>` (`CONSOLE_PRINTER`)** — *Side-Effect / Output Action*  
   - **Signature:** `void accept(String line)`  
   - **Implementation:** `line -> System.out.println("  " + line)`  
   - **Role:** Consumes each formatted string and prints it (returns `void`). Accepting `Consumer<String>` as a parameter also makes `printPassedStudents()` easy to unit-test with an in-memory list (`printedLines::add`).

**Combined Flow:** `students.stream()` → `.filter(PASSED_STUDENT)` → `.map(STUDENT_FORMATTER)` → `.forEach(CONSOLE_PRINTER)`.

---

## 2. Stream API Operations (`java.util.stream`)

Streams process collections declaratively without manual `for` loops or shared mutable accumulators:

| Operation | Type | Used In | What It Does |
|---|---|---|---|
| `filter(Predicate)` | Intermediate (lazy) | `printPassedStudents`, `countPassedStudents`, `findStudentById` | Keeps only elements matching a condition (e.g., non-null, `marks >= 50`, or matching `id`) |
| `map(Function)` | Intermediate (lazy) | `printPassedStudents`, `buildStudentReport` | Transforms each `Student` into a formatted `String` |
| `mapToInt(Student::marks)` | Intermediate (primitive) | `findHighestMark`, `calculateAverageMark` | Extracts primitive `int` marks into an `IntStream`, avoiding boxing overhead |
| `count()` | Terminal | `countPassedStudents` | Counts elements passing `PASSED_STUDENT` (`9`) |
| `max()` | Terminal | `findHighestMark` | Returns `OptionalInt` with the maximum mark across all 12 students (`96`), or empty if list is empty |
| `average()` | Terminal | `calculateAverageMark` | Returns `OptionalDouble` with the mean across all 12 students (`64.58`), or empty if list is empty |
| `findFirst()` | Terminal (short-circuit) | `findStudentById` | Stops as soon as the matching student ID is found and returns `Optional<Student>` |
| `collect(Collectors.joining(...))` | Terminal | `buildStudentReport` | Joins formatted per-student grade lines cleanly with newline separators |
| `forEach(Consumer)` | Terminal | `printPassedStudents` | Applies the `Consumer` printing action to each formatted element |

---

## 3. Modern Java (8–21) Features Used

- **Java `record` (`Student`):** Immutable data carrier (`id`, `name`, `marks`) with a compact constructor enforcing `id > 0`, non-blank `name`, and `0 <= marks <= 100`.
- **`Optional<Student>`:** `findStudentById()` returns `Optional<Student>` instead of `null`, handled safely with `ifPresentOrElse()`, `map()`, and `orElse()` (never calling unsafe `.get()`).
- **Text Blocks (`"""`):** `buildStudentReport()` formats the multi-line summary box (total, passed, failed, highest, average, pass-rate summary, and student grade details) without `\n` concatenation clutter.
- **Switch Expressions (`->`):** `calculateGrade(int marks)` validates `0–100` and switches on `marks / 10` (`10, 9 -> "A"`, `8 -> "B"`, `7 -> "C"`, `6 -> "D"`, `5 -> "E"`, `default -> "F"`), preventing `break` fall-through bugs.
