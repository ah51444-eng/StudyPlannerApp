Campus Study Session & Grade Planner (`StudyPlannerApp`)
Project Description
StudyPlannerApp is a console-based Java application created for the Programming Principles I (CSCI 1301) Honors Project. It helps students organize their academic courses, track target versus current grades, log weekly study sessions, and visualize completed study minutes across courses and days of the week.
The application persists course and session records to a local text file (`data/sessions.txt`) so progress is saved between runs.
---
Repository Structure
```text
StudyPlannerApp/
├── README.md
├── .gitignore
├── src/
│   ├── Main.java
│   ├── Course.java
│   └── StudySession.java
└── data/
    └── sessions.txt
```
---
How to Run the Program
Option 1: Run in Eclipse
Open the `StudyPlannerApp` project in Eclipse.
Ensure a `data/` folder exists in the project root directory (at the same level as `src/`).
Right-click `src/Main.java` in Package Explorer and select Run As > Java Application.
Use the numbered menu options (`0`–`6`) in the Console view to interact with the planner.
Option 2: Compile and Run from Terminal
From the root of the repository:
```bash
mkdir -p out data
javac -d out src/Course.java src/StudySession.java src/Main.java
java -cp out Main
```
---
Features and Functionality
Course & Grade Management: Add courses with course code normalization, credit hours, current grade, and target grade, and automatically compute points needed to reach each target as well as a credit-weighted average.
Study Session Logging: Record individual study sessions by course, day of the week, planned minutes, completed minutes, and study topic, along with completion percentage calculations.
Weekly Course-by-Day Summary Table: Aggregates logged study minutes into a 2D table displaying daily and total minutes per course from Monday through Sunday.
Input Validation & Safe Menu Loop: Validates numeric ranges and text fields so invalid entries prompt a retry instead of crashing the program.
Automatic File Persistence: Loads saved courses and study sessions from `data/sessions.txt` on startup and saves updates on demand or upon exit.
---
Concepts from Programming Principles I Used
Java Fundamentals (Ch. 1–6): Primitive variables, expressions, `if`/`else` and `switch` selection statements, `for` and `while` loops, and modular static helper methods with parameters and return values in `Main.java`.
Strings, Characters, and Math (Ch. 4): String trimming, splitting (`String.split`), case formatting, character validation with `Character.isLetterOrDigit` and `Character.toUpperCase`, and calculations using `Math.max` and `Math.round`.
Arrays and Data Organization (Ch. 7–8): Dynamic storage using `ArrayList<Course>` and `ArrayList<StudySession>`, paired with a two-dimensional array (`double[][] minutesGrid`) to tabulate study minutes across courses and days of the week.
Objects and Classes (Ch. 9): Two dedicated custom classes (`Course` and `StudySession`) outside `Main`, featuring `private` instance fields, constructors, validated setters, getters, custom business methods (`pointsToTarget()`, `completionRatePercent()`), and formatted `toString()` overrides.
Exception Handling and Text I/O (Ch. 12): `try`/`catch` blocks (`NumberFormatException`, `IllegalArgumentException`, and `IOException`) to handle invalid user input and file errors, along with `BufferedReader` and `BufferedWriter` for reading and writing `data/sessions.txt`.
---
Reflection
What I Learned
Building `StudyPlannerApp` reinforced how object-oriented design keeps a multi-feature program organized. Separating course rules into `Course.java` and session calculations into `StudySession.java` made `Main.java` much cleaner and easier to debug than storing everything in parallel arrays. Working with `try`/`catch` blocks and file I/O also demonstrated how defensive validation prevents unexpected user input or malformed file lines from breaking program execution.
Challenges Faced
Standardizing User Input: Matching study sessions to courses and days of the week initially risked mismatches when users entered lowercase letters or extra spaces (such as `"csci 1301"` vs. `"CSCI1301"`). Normalizing course codes and day prefixes inside the setter methods resolved this reliably.
Building the 2D Summary Grid: Mapping `ArrayList` records into row and column indices for the `minutesGrid` 2D array required careful index lookup helper methods (`findCourseIndex` and `findDayIndex`) so unmatched entries would not cause out-of-bounds errors.
Managing Project Structure & Git Workflow: Organizing source files under `src/`, keeping generated IDE build artifacts out of version control with `.gitignore`, and structuring commits incrementally helped maintain a clean repository history.
