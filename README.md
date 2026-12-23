# School Management System

A console-based School Management System developed in Java as a
four-member group project. The application provides separate access for
Students, Teachers, and Admins, with records stored in local text files.

## Features

### Student

-   Log in using roll number, class, and PIN.
-   View assigned subjects and examination results.
-   View school notices.
-   Change personal PIN.

### Teacher

-   Log in using teacher ID and PIN.
-   Search for students by class and roll number.
-   View student profiles, subjects, and marks.
-   Add or update marks (0--100).
-   Post notices and change personal PIN.

### Admin

-   Log in using admin ID and PIN.
-   Add new student and teacher records.
-   Assign classes and subjects to students.
-   Add school notices and change personal PIN.

## Project Structure

``` text
School-Management-System/
│
├── Main.java
└── data/
    ├── admins.txt
    ├── notices.txt
    ├── results.txt
    ├── students.txt
    ├── subjects.txt
    └── teachers.txt
```

`Main.java` contains the application code. The `data` folder stores the
records used by the program. Keep this folder in the project directory
when running the application.

## Data Storage

The system uses text files for permanent local storage. Each record is
stored on a separate line, with fields separated by commas. Multiple
subjects in a record are separated by semicolons.

  File             Stored information
  ---------------- --------------------------------------------
  `students.txt`   Roll number, name, contact, class, PIN
  `subjects.txt`   Student roll number and assigned subjects
  `results.txt`    Student roll number, subject, marks
  `teachers.txt`   Teacher ID, name, subjects, PIN
  `admins.txt`     Admin ID, name, PIN
  `notices.txt`    Name of the person posting and notice text

The program reads records using `Scanner` and writes or updates them
using `FileOutputStream` and `PrintStream`.

## Technologies Used

-   **Language:** Java
-   **Input:** Console / terminal
-   **Storage:** Local text files
-   **Java libraries:** `java.io` and `java.util`

## How to Run

1.  Install the Java Development Kit (JDK).

2.  Open a terminal in the project directory (the directory containing
    `Main.java`).

3.  Compile the program:

    ``` bash
    javac Main.java
    ```

4.  Run the application:

    ``` bash
    java Main
    ```

5.  Select Student, Teacher, or Admin from the main menu and follow the
    prompts.

**Important:** Keep the `data` folder alongside `Main.java`. The
application uses relative file paths and expects the data files to be
inside this folder.

## Project Notes

-   The application supports Classes 6 to 10.
-   Login is limited to three attempts.
-   Student and teacher PINs must contain exactly four digits.
-   Marks are accepted from 0 to 100.
-   PINs and records are stored as plain text. This project is intended
    for educational use, not production deployment.

## Group Project

**Project:** School Management System\
**Team size:** 4 members\
**Course:** \[PROGRAMMING FUNDAMENTALS]\
**Institution:** \[COMSATS UNIVERRSITY ISLAMABAD\]

### Team Members

1.  \[Member 1 -- Name / Roll Number\]
2.  \[Member 2 -- Name / Roll Number\]
3.  \[Member 3 -- Name / Roll Number\]
4.  \[Member 4 -- Name / Roll Number\]
