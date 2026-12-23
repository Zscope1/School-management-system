/*
 * SCHOOL MANAGEMENT SYSTEM (terminal based, single file)
 * Roles: Student, Teacher, Admin
 *
 * All data is stored in text files inside the "data" folder.
 * Each file has one record per line, with fields separated by commas:
 *   data/students.txt : roll,name,contact,class,pin
 *   data/subjects.txt : roll,subject1;subject2;subject3
 *   data/results.txt  : roll,subject,marks
 *   data/teachers.txt : id,name,subject1;subject2,pin
 *   data/admins.txt   : id,name,pin
 *   data/notices.txt  : postedBy,notice text
 *
 * Writing files uses FileOutputStream + PrintStream.
 * Reading files uses Scanner on a File.
 */

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;


public class Main {

    // ================= FILE NAMES AND SETTINGS =================
    static final String DATA_FOLDER = "data";
    static final String STUDENTS = DATA_FOLDER + "/students.txt";
    static final String SUBJECTS = DATA_FOLDER + "/subjects.txt";
    static final String RESULTS = DATA_FOLDER + "/results.txt";
    static final String TEACHERS = DATA_FOLDER + "/teachers.txt";
    static final String ADMINS = DATA_FOLDER + "/admins.txt";
    static final String NOTICES = DATA_FOLDER + "/notices.txt";

    static final String[] CLASSES = {"Class 6", "Class 7", "Class 8", "Class 9", "Class 10"};
    static final int MAX_ATTEMPTS = 3;

    // One Scanner for the keyboard, used by every method
    static Scanner input = new Scanner(System.in);

    // ============================================================
    // SECTION 1: FILE METHODS
    // ============================================================

    // Reads every non-empty line of a file into a list (empty list if the file is missing)
    static ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<String>();
        try {
            Scanner fileScanner = new Scanner(new File(fileName));
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
            fileScanner.close();
        } catch (FileNotFoundException e) {
            // file is missing, so we just return the empty list
        }
        return lines;
    }

    // Overwrites a file with the given lines
    static void writeLines(String fileName, ArrayList<String> lines) {
        try {
            PrintStream out = new PrintStream(new FileOutputStream(fileName));
            for (int i = 0; i < lines.size(); i++) {
                out.println(lines.get(i));
            }
            out.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not write to " + fileName);
        }
    }

    // Adds one line at the end of a file
    static void appendLine(String fileName, String line) {
        try {
            PrintStream out = new PrintStream(new FileOutputStream(fileName, true));
            out.println(line);
            out.close();
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not write to " + fileName);
        }
    }

    // Finds the line whose FIRST field equals key and returns its fields (null if not found)
    static String[] findRecord(String fileName, String key) {
        ArrayList<String> lines = readLines(fileName);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",", -1);
            if (parts[0].equalsIgnoreCase(key)) {
                return parts;
            }
        }
        return null;
    }

    // Replaces the line whose FIRST field equals key with newLine (read all, change one, write all)
    static void updateRecord(String fileName, String key, String newLine) {
        ArrayList<String> lines = readLines(fileName);
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",", -1);
            if (parts[0].equalsIgnoreCase(key)) {
                lines.set(i, newLine);
                break;
            }
        }
        writeLines(fileName, lines);
    }

    // Joins the fields of a record back into one line separated by commas
    static String makeLine(String[] parts) {
        String line = "";
        for (int i = 0; i < parts.length; i++) {
            line = line + parts[i] + (i < parts.length - 1 ? "," : "");
        }
        return line;
    }

    // ============================================================
    // SECTION 2: INPUT AND CHECKING METHODS
    // ============================================================

    // Prints a prompt and returns the typed line
    static String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    // Keeps asking until the user types a whole number from min to max
    // (when there is no real limit, we pass 0 and Integer.MAX_VALUE)
    static int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readText(prompt);
            try {
                int number = Integer.parseInt(text);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // not a number, the message below is shown
            }
            System.out.println("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }

    // An ID / roll number must not be empty, not "0", and must not contain spaces or commas
    static boolean isValidId(String id) {
        return !id.isEmpty() && !id.equals("0") && !id.contains(" ") && !id.contains(",");
    }

    // A PIN must be exactly 4 digits
    static boolean isValidPin(String pin) {
        if (pin.length() != 4) {
            return false;
        }
        for (int i = 0; i < pin.length(); i++) {
            if (!Character.isDigit(pin.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // ============================================================
    // SECTION 3: SHARED METHODS (used by more than one role)
    // ============================================================

    // Shows the class list. Returns the chosen class, or null if the user goes back
    static String selectClass() {
        System.out.println("\n--- Select Class ---");
        for (int i = 0; i < CLASSES.length; i++) {
            System.out.println((i + 1) + ". " + CLASSES[i]);
        }
        System.out.println("0. Go back");
        int choice = readInt("Enter choice: ", 0, CLASSES.length);
        if (choice == 0) {
            return null;
        }
        return CLASSES[choice - 1];
    }

    // Login for all roles. Returns the user's record, or null if they go back or fail 3 times.
    // pinIndex = position of the PIN in the record.
    // requiredClass = only for students (the class they chose), otherwise null.
    static String[] loginUser(String fileName, String idLabel, int pinIndex, String requiredClass) {
        System.out.println("\n--- Login (enter 0 as " + idLabel + " to go back) ---");
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String id = readText(idLabel + ": ");
            if (id.equals("0")) {
                return null;
            }
            String pin = readText("PIN: ");
            String[] record = findRecord(fileName, id);
            boolean ok = record != null && record[pinIndex].equals(pin);
            if (ok && requiredClass != null && !record[3].equals(requiredClass)) {
                ok = false;
            }
            if (ok) {
                return record;
            }
            System.out.println("Wrong " + idLabel + " or PIN. Attempts left: " + (MAX_ATTEMPTS - attempt));
        }
        System.out.println("Too many wrong attempts.\nAccess Denied.");
        return null;
    }

    // Lets a logged-in user change their own PIN
    static void changePin(String fileName, String id, int pinIndex) {
        System.out.println("\n--- Change PIN ---");
        String[] record = findRecord(fileName, id);
        String oldPin = readText("Enter current PIN (0 to go back): ");
        if (oldPin.equals("0")) {
            return;
        }
        if (!record[pinIndex].equals(oldPin)) {
            System.out.println("Current PIN is wrong.");
            return;
        }
        String newPin = readText("Enter new 4-digit PIN: ");
        if (!isValidPin(newPin)) {
            System.out.println("PIN must be exactly 4 digits. PIN not changed.");
            return;
        }
        record[pinIndex] = newPin;
        updateRecord(fileName, id, makeLine(record));
        System.out.println("PIN changed successfully.");
    }

    // Prints all notices
    static void showNotices() {
        System.out.println("\n===== Notice Board =====");
        ArrayList<String> notices = readLines(NOTICES);
        if (notices.isEmpty()) {
            System.out.println("No notices yet.");
            return;
        }
        for (int i = 0; i < notices.size(); i++) {
            String[] parts = notices.get(i).split(",", 2);
            String text = parts.length > 1 ? parts[1] : "";
            System.out.println((i + 1) + ". [" + parts[0] + "] " + text);
        }
    }

    // Adds a notice posted by the given person (a teacher's name or "Admin")
    static void addNotice(String postedBy) {
        System.out.println("\n--- Add a Notice (leave empty to go back) ---");
        String text = readText("Notice: ");
        if (text.isEmpty()) {
            System.out.println("Cancelled.");
            return;
        }
        appendLine(NOTICES, postedBy + "," + text);
        System.out.println("Notice added.");
    }

    // Returns the subjects of a student as an array (empty array if none)
    static String[] subjectsOf(String roll) {
        String[] record = findRecord(SUBJECTS, roll);
        if (record == null || record.length < 2 || record[1].isEmpty()) {
            return new String[0];
        }
        return record[1].split(";");
    }

    // Prints the subjects of a student
    static void showSubjects(String roll) {
        System.out.println("\n===== Subjects =====");
        String[] subjects = subjectsOf(roll);
        if (subjects.length == 0) {
            System.out.println("No subjects assigned yet.");
            return;
        }
        for (int i = 0; i < subjects.length; i++) {
            System.out.println((i + 1) + ". " + subjects[i]);
        }
    }

    // Prints the results of a student with total and percentage
    static void showResults(String roll) {
        System.out.println("\n===== Results =====");
        ArrayList<String> lines = readLines(RESULTS);
        int count = 0;
        int total = 0;
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",", -1);
            if (parts[0].equals(roll)) {
                int marks = Integer.parseInt(parts[2]);
                System.out.println(parts[1] + " : " + marks + "/100");
                total = total + marks;
                count++;
            }
        }
        if (count == 0) {
            System.out.println("No results uploaded yet.");
            return;
        }
        double percentage = (double) total / count;
        System.out.println("-----------------------");
        System.out.println("Total      : " + total + "/" + (count * 100));
        System.out.printf("Percentage : %.1f%%%n", percentage);
    }

    // ============================================================
    // SECTION 4: STUDENT SIDE
    // ============================================================

    // Class selection -> login -> student menu
    static void studentSide() {
        while (true) {
            String chosenClass = selectClass();
            if (chosenClass == null) {
                return;
            }
            String[] student = loginUser(STUDENTS, "Roll number", 4, chosenClass);
            if (student != null) {
                studentMenu(student);
                return;
            }
        }
    }

    // The student menu
    static void studentMenu(String[] student) {
        String roll = student[0];
        System.out.println("\nWelcome, " + student[1] + " (" + student[3] + ")");
        while (true) {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. Subjects");
            System.out.println("2. Results");
            System.out.println("3. Notice board");
            System.out.println("4. Change PIN");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 4);
            switch (choice) {
                case 1: showSubjects(roll); break;
                case 2: showResults(roll); break;
                case 3: showNotices(); break;
                case 4: changePin(STUDENTS, roll, 4); break;
                case 0: return;
            }
        }
    }

    // ============================================================
    // SECTION 5: TEACHER SIDE
    // ============================================================

    // Login -> profile -> teacher menu
    static void teacherSide() {
        String[] teacher = loginUser(TEACHERS, "Teacher ID", 3, null);
        if (teacher == null) {
            return;
        }
        System.out.println("\n===== Teacher Profile =====");
        System.out.println("ID       : " + teacher[0]);
        System.out.println("Name     : " + teacher[1]);
        System.out.println("Subjects : " + teacher[2].replace(";", ", "));
        teacherMenu(teacher);
    }

    // The teacher menu
    static void teacherMenu(String[] teacher) {
        while (true) {
            System.out.println("\n===== TEACHER MENU =====");
            System.out.println("1. Student data");
            System.out.println("2. Add a notice");
            System.out.println("3. Change PIN");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 3);
            switch (choice) {
                case 1: teacherStudentData(); break;
                case 2: addNotice(teacher[1]); break;
                case 3: changePin(TEACHERS, teacher[0], 3); break;
                case 0: return;
            }
        }
    }

    // Class selection -> roll number -> student profile -> marks menu
    static void teacherStudentData() {
        while (true) {
            String chosenClass = selectClass();
            if (chosenClass == null) {
                return;
            }
            while (true) {
                System.out.println("\n--- " + chosenClass + " (enter 0 as roll number to go back) ---");
                String roll = readText("Roll number: ");
                if (roll.equals("0")) {
                    break;
                }
                String[] student = findRecord(STUDENTS, roll);
                if (student == null || !student[3].equals(chosenClass)) {
                    System.out.println("No student with that roll number in " + chosenClass + ".");
                    continue;
                }
                String[] subjects = subjectsOf(student[0]);
                String subjectList = "";
                for (int i = 0; i < subjects.length; i++) {
                    subjectList = subjectList + subjects[i] + (i < subjects.length - 1 ? ", " : "");
                }
                System.out.println("\n===== Student Profile =====");
                System.out.println("Roll number : " + student[0]);
                System.out.println("Name        : " + student[1]);
                System.out.println("Contact     : " + student[2]);
                System.out.println("Class       : " + student[3]);
                System.out.println("Subjects    : " + subjectList);
                studentMarksMenu(student);
            }
        }
    }

    // Menu to check or update the marks of one student
    static void studentMarksMenu(String[] student) {
        while (true) {
            System.out.println("\n--- Marks for " + student[1] + " ---");
            System.out.println("1. Check marks");
            System.out.println("2. Update marks");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 2);
            if (choice == 1) {
                showResults(student[0]);
            } else if (choice == 2) {
                updateMarks(student[0]);
            } else {
                return;
            }
        }
    }

    // Asks for a subject and new marks, then saves them
    static void updateMarks(String roll) {
        String[] subjects = subjectsOf(roll);
        if (subjects.length == 0) {
            System.out.println("This student has no subjects assigned.");
            return;
        }
        System.out.println("\nChoose the subject:");
        for (int i = 0; i < subjects.length; i++) {
            System.out.println((i + 1) + ". " + subjects[i]);
        }
        System.out.println("0. Go back");
        int choice = readInt("Enter choice: ", 0, subjects.length);
        if (choice == 0) {
            return;
        }
        String subject = subjects[choice - 1];
        int marks = readInt("Enter marks for " + subject + " (0-100, or -1 to cancel): ", -1, 100);
        if (marks == -1) {
            System.out.println("Cancelled.");
            return;
        }
        saveMarks(roll, subject, marks);
        System.out.println("Marks saved: " + subject + " = " + marks);
    }

    // Changes the marks line if it exists, otherwise adds a new line
    static void saveMarks(String roll, String subject, int marks) {
        ArrayList<String> lines = readLines(RESULTS);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",", -1);
            if (parts[0].equals(roll) && parts[1].equalsIgnoreCase(subject)) {
                lines.set(i, roll + "," + subject + "," + marks);
                found = true;
                break;
            }
        }
        if (!found) {
            lines.add(roll + "," + subject + "," + marks);
        }
        writeLines(RESULTS, lines);
    }

    // ============================================================
    // SECTION 6: ADMIN SIDE
    // ============================================================

    // Login -> profile -> admin menu
    static void adminSide() {
        String[] admin = loginUser(ADMINS, "Admin ID", 2, null);
        if (admin == null) {
            return;
        }
        System.out.println("\n===== Admin Profile =====");
        System.out.println("ID   : " + admin[0]);
        System.out.println("Name : " + admin[1]);
        adminMenu(admin);
    }

    // The admin menu
    static void adminMenu(String[] admin) {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Add a student");
            System.out.println("2. Add a teacher");
            System.out.println("3. Add a notice");
            System.out.println("4. Change PIN");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 4);
            switch (choice) {
                case 1: addStudent(); break;
                case 2: addTeacher(); break;
                case 3: addNotice("Admin"); break;
                case 4: changePin(ADMINS, admin[0], 2); break;
                case 0: return;
            }
        }
    }

    // Asks for subjects one by one. Returns them joined with ";" or null if none were entered
    static String readSubjects() {
        String subjects = "";
        int count = 0;
        System.out.println("Enter subjects one by one (press Enter on an empty line when finished):");
        while (true) {
            String subject = readText("Subject " + (count + 1) + ": ").replace(",", " ").replace(";", " ").trim();
            if (subject.isEmpty()) {
                break;
            }
            subjects = subjects + (count == 0 ? "" : ";") + subject;
            count++;
        }
        if (count == 0) {
            return null;
        }
        return subjects;
    }

    // Asks for a new 4-digit PIN. Returns null if the admin cancels with 0
    static String readNewPin() {
        while (true) {
            String pin = readText("Set a 4-digit PIN (0 to cancel): ");
            if (pin.equals("0")) {
                return null;
            }
            if (isValidPin(pin)) {
                return pin;
            }
            System.out.println("PIN must be exactly 4 digits.");
        }
    }

    // Adds a new student to students.txt and subjects.txt
    static void addStudent() {
        System.out.println("\n--- Add a Student (enter 0 as roll number to go back) ---");
        String roll = readText("Roll number: ");
        if (roll.equals("0")) {
            return;
        }
        if (!isValidId(roll)) {
            System.out.println("Invalid roll number (no spaces or commas allowed).");
            return;
        }
        if (findRecord(STUDENTS, roll) != null) {
            System.out.println("A student with this roll number already exists.");
            return;
        }
        String name = readText("Name: ").replace(",", " ").trim();
        String contact = readText("Contact: ").replace(",", " ").trim();
        if (name.isEmpty() || contact.isEmpty()) {
            System.out.println("Name and contact cannot be empty. Student not added.");
            return;
        }
        String chosenClass = selectClass();
        if (chosenClass == null) {
            return;
        }
        String pin = readNewPin();
        if (pin == null) {
            return;
        }
        String subjects = readSubjects();
        if (subjects == null) {
            System.out.println("At least one subject is needed. Student not added.");
            return;
        }

        appendLine(STUDENTS, roll + "," + name + "," + contact + "," + chosenClass + "," + pin);
        appendLine(SUBJECTS, roll + "," + subjects);
        System.out.println("Student added successfully.");
    }

    // Adds a new teacher to teachers.txt
    static void addTeacher() {
        System.out.println("\n--- Add a Teacher (enter 0 as teacher ID to go back) ---");
        String id = readText("Teacher ID: ");
        if (id.equals("0")) {
            return;
        }
        if (!isValidId(id)) {
            System.out.println("Invalid ID (no spaces or commas allowed).");
            return;
        }
        if (findRecord(TEACHERS, id) != null) {
            System.out.println("A teacher with this ID already exists.");
            return;
        }
        String name = readText("Name: ").replace(",", " ").trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty. Teacher not added.");
            return;
        }
        String subjects = readSubjects();
        if (subjects == null) {
            System.out.println("At least one subject is needed. Teacher not added.");
            return;
        }
        String pin = readNewPin();
        if (pin == null) {
            return;
        }
        appendLine(TEACHERS, id + "," + name + "," + subjects + "," + pin);
        System.out.println("Teacher added successfully.");
    }

    // ============================================================
    // SECTION 7: MAIN
    // ============================================================

    // Start screen: choose a role
    public static void main(String[] args) {
        while (true) {
            System.out.println("\n==============================");
            System.out.println("   SCHOOL MANAGEMENT SYSTEM");
            System.out.println("==============================");
            System.out.println("1. Student");
            System.out.println("2. Teacher");
            System.out.println("3. Admin");
            System.out.println("0. Exit");
            int choice = readInt("Enter choice: ", 0, 3);
            switch (choice) {
                case 1: studentSide(); break;
                case 2: teacherSide(); break;
                case 3: adminSide(); break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
            }
        }
    }
}
