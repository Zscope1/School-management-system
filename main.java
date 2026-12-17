import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Scanner;

/*
 * SCHOOL MANAGEMENT SYSTEM (Terminal based, single file)
 * Roles: Student, Teacher, Admin
 *
 * Data is stored in simple text files inside the "data" folder
 * (one record per line, fields separated by commas):
 *   data/students.txt : roll,name,contact,class,pin
 *   data/subjects.txt : roll,subject1;subject2;subject3
 *   data/results.txt  : roll,subject,marks
 *   data/fees.txt     : roll,amount,status            (status = PAID or UNPAID)
 *   data/teachers.txt : id,name,subject1;subject2,salary,salaryStatus,pin
 *   data/admins.txt   : id,name,pin
 *   data/notices.txt  : postedBy,notice text
 *
 * Writing files uses FileOutputStream + PrintStream.
 * Reading files uses Scanner on a File.
 */
public class Main {

    // ================= FILE NAMES AND SETTINGS =================
    static final String DATA_FOLDER = "data";
    static final String STUDENTS = DATA_FOLDER + "/students.txt";
    static final String SUBJECTS = DATA_FOLDER + "/subjects.txt";
    static final String RESULTS = DATA_FOLDER + "/results.txt";
    static final String FEES = DATA_FOLDER + "/fees.txt";
    static final String TEACHERS = DATA_FOLDER + "/teachers.txt";
    static final String ADMINS = DATA_FOLDER + "/admins.txt";
    static final String NOTICES = DATA_FOLDER + "/notices.txt";

    static final String[] CLASSES = {"Class 6", "Class 7", "Class 8", "Class 9", "Class 10"};
    static final int MAX_ATTEMPTS = 3;

    // One Scanner for the keyboard, used everywhere
    static Scanner input = new Scanner(System.in);

    // ============================================================
    // SECTION 1: FILE HELPER METHODS
    // ============================================================

    // Reads every non-empty line of a file into a list (empty list if file is missing)
    static ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<String>();
        try (Scanner fileScanner = new Scanner(new File(fileName))) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (FileNotFoundException e) {
            // File does not exist yet, so we simply return an empty list
        }
        return lines;
    }

    // Overwrites a file with the given lines
    static void writeLines(String fileName, ArrayList<String> lines) {
        try (PrintStream out = new PrintStream(new FileOutputStream(fileName))) {
            for (String line : lines) {
                out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not write to " + fileName);
        }
    }

    // Adds one line at the end of a file
    static void appendLine(String fileName, String line) {
        try (PrintStream out = new PrintStream(new FileOutputStream(fileName, true))) {
            out.println(line);
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not write to " + fileName);
        }
    }

    // Finds the line whose FIRST field equals key, returns its fields (or null if not found)
    static String[] findRecord(String fileName, String key) {
        for (String line : readLines(fileName)) {
            String[] parts = line.split(",", -1);
            if (parts[0].equalsIgnoreCase(key)) {
                return parts;
            }
        }
        return null;
    }

    // Replaces the line whose FIRST field equals key with newLine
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

    // Creates a data file with starting (sample) lines only if it does not exist yet
    static void createIfMissing(String fileName, String... startLines) {
        File file = new File(fileName);
        if (!file.exists()) {
            ArrayList<String> lines = new ArrayList<String>();
            for (String line : startLines) {
                lines.add(line);
            }
            writeLines(fileName, lines);
        }
    }

    // Creates all data files with some sample records on the first run
    static void setupFiles() {
        // Make sure the data folder exists (FileOutputStream cannot create folders)
        new File(DATA_FOLDER).mkdirs();

        createIfMissing(STUDENTS,
                "101,Ali Khan,0300-1111111,Class 9,1111",
                "102,Sara Ahmed,0311-2222222,Class 9,2222",
                "201,Usman Raza,0322-3333333,Class 10,3333");
        createIfMissing(SUBJECTS,
                "101,Math;Physics;English",
                "102,Math;Physics;English",
                "201,Math;Chemistry;English");
        createIfMissing(RESULTS,
                "101,Math,85",
                "101,Physics,78",
                "102,Math,90");
        createIfMissing(FEES,
                "101,5000,PAID",
                "102,5000,UNPAID",
                "201,6000,UNPAID");
        createIfMissing(TEACHERS,
                "T1,Mr. Hamza,Math;Physics,40000,PAID,1234",
                "T2,Ms. Ayesha,English;Chemistry,38000,UNPAID,5678");
        createIfMissing(ADMINS,
                "A1,Principal Malik,9999");
        createIfMissing(NOTICES,
                "Admin,Welcome to the new school management system.",
                "Mr. Hamza,Math test for Class 9 on Monday.");
    }

    // ============================================================
    // SECTION 2: INPUT AND SMALL UTILITY METHODS
    // ============================================================

    // Prints a prompt and returns the typed line
    static String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    // Keeps asking until the user types a whole number between min and max
    static int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readText(prompt);
            try {
                int number = Integer.parseInt(text);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // falls through to the error message below
            }
            System.out.println("Invalid input. Enter a number from " + min + " to " + max + ".");
        }
    }

    // Converts text to a number, returns 0 if it is not a valid number
    static int toNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Removes characters that would break our file format
    static String cleanField(String text) {
        return text.replace(",", " ").replace(";", " ").trim();
    }

    // An ID / roll number must not be empty, must not contain spaces and cannot be 0
    static boolean isValidId(String id) {
        return !id.isEmpty() && !id.equals("0") && !id.contains(" ")
                && !id.contains(",") && !id.contains(";");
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

    // Asks yes/no
    static boolean confirm(String question) {
        return readText(question + " (y/n): ").equalsIgnoreCase("y");
    }

    // Returns the grade for a percentage
    static String gradeFor(double percentage) {
        if (percentage >= 80) {
            return "A";
        } else if (percentage >= 70) {
            return "B";
        } else if (percentage >= 60) {
            return "C";
        } else if (percentage >= 50) {
            return "D";
        }
        return "F";
    }

    // Returns true if the semicolon-separated list contains the item (ignoring case)
    static boolean listContains(String semicolonList, String item) {
        String[] items = semicolonList.split(";");
        for (int i = 0; i < items.length; i++) {
            if (items[i].trim().equalsIgnoreCase(item.trim())) {
                return true;
            }
        }
        return false;
    }

    // Returns the student's name from a roll number
    static String studentName(String roll) {
        String[] student = findRecord(STUDENTS, roll);
        if (student == null) {
            return "Unknown";
        }
        return student[1];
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

    // Generic login. Returns the user's record, or null if they went back / failed 3 times.
    // pinIndex = position of the PIN in the record.
    // requiredClass = only for students (must match the class they chose), otherwise null.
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
        System.out.println("Too many wrong attempts.");
        return null;
    }

    // Lets a logged-in user change their own PIN
    static void changePin(String fileName, String id, int pinIndex) {
        System.out.println("\n--- Change PIN (enter 0 to go back) ---");
        String[] record = findRecord(fileName, id);
        String oldPin = readText("Enter current PIN: ");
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
        String again = readText("Confirm new PIN: ");
        if (!newPin.equals(again)) {
            System.out.println("PINs do not match. PIN not changed.");
            return;
        }
        record[pinIndex] = newPin;
        updateRecord(fileName, id, String.join(",", record));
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

    // Adds a notice posted by the given person (teacher name or "Admin")
    static void addNotice(String postedBy) {
        System.out.println("\n--- Add a Notice (leave empty to go back) ---");
        String text = readText("Notice: ");
        if (text.isEmpty()) {
            System.out.println("Cancelled.");
            return;
        }
        appendLine(NOTICES, cleanField(postedBy) + "," + text);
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

    // Prints the results of a student with total, percentage and grade
    static void showResults(String roll) {
        System.out.println("\n===== Results =====");
        int count = 0;
        int total = 0;
        for (String line : readLines(RESULTS)) {
            String[] parts = line.split(",", -1);
            if (parts[0].equals(roll)) {
                int marks = toNumber(parts[2]);
                System.out.println(parts[1] + " : " + marks + "/100");
                total += marks;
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
        System.out.println("Grade      : " + gradeFor(percentage));
    }

    // Prints the fee status of a student
    static void showFeeStatus(String roll) {
        System.out.println("\n===== Fee Status =====");
        String[] fee = findRecord(FEES, roll);
        if (fee == null) {
            System.out.println("No fee record found.");
            return;
        }
        System.out.println("Fee amount : Rs " + fee[1]);
        System.out.println("Status     : " + fee[2]);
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

    static void studentMenu(String[] student) {
        String roll = student[0];
        System.out.println("\nWelcome, " + student[1] + " (" + student[3] + ")");
        while (true) {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. Subjects");
            System.out.println("2. Results");
            System.out.println("3. Fee status");
            System.out.println("4. Notice board");
            System.out.println("5. Change PIN");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 5);
            switch (choice) {
                case 1:
                    showSubjects(roll);
                    break;
                case 2:
                    showResults(roll);
                    break;
                case 3:
                    showFeeStatus(roll);
                    break;
                case 4:
                    showNotices();
                    break;
                case 5:
                    changePin(STUDENTS, roll, 4);
                    break;
                case 0:
                    return;
            }
        }
    }

    // ============================================================
    // SECTION 5: TEACHER SIDE
    // ============================================================

    static void teacherSide() {
        String[] teacher = loginUser(TEACHERS, "Teacher ID", 5, null);
        if (teacher == null) {
            return;
        }
        System.out.println("\n===== Teacher Profile =====");
        System.out.println("ID       : " + teacher[0]);
        System.out.println("Name     : " + teacher[1]);
        System.out.println("Subjects : " + teacher[2].replace(";", ", "));
        teacherMenu(teacher);
    }

    static void teacherMenu(String[] teacher) {
        while (true) {
            System.out.println("\n===== TEACHER MENU =====");
            System.out.println("1. Student data");
            System.out.println("2. Add a notice");
            System.out.println("3. Salary status");
            System.out.println("4. Change PIN");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 4);
            switch (choice) {
                case 1:
                    teacherStudentData(teacher);
                    break;
                case 2:
                    addNotice(teacher[1]);
                    break;
                case 3:
                    showTeacherSalary(teacher[0]);
                    break;
                case 4:
                    changePin(TEACHERS, teacher[0], 5);
                    break;
                case 0:
                    return;
            }
        }
    }

    // Class selection -> roll number -> student profile -> marks menu
    static void teacherStudentData(String[] teacher) {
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
                System.out.println("\n===== Student Profile =====");
                System.out.println("Roll number : " + student[0]);
                System.out.println("Name        : " + student[1]);
                System.out.println("Contact     : " + student[2]);
                System.out.println("Class       : " + student[3]);
                String[] subjects = subjectsOf(student[0]);
                System.out.println("Subjects    : " + String.join(", ", subjects));
                studentMarksMenu(teacher, student);
            }
        }
    }

    static void studentMarksMenu(String[] teacher, String[] student) {
        while (true) {
            System.out.println("\n--- Marks for " + student[1] + " ---");
            System.out.println("1. Check marks");
            System.out.println("2. Update marks");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 2);
            if (choice == 1) {
                showResults(student[0]);
            } else if (choice == 2) {
                updateMarks(teacher, student);
            } else {
                return;
            }
        }
    }

    // A teacher can only update marks of subjects they teach
    static void updateMarks(String[] teacher, String[] student) {
        String[] subjects = subjectsOf(student[0]);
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
        if (!listContains(teacher[2], subject)) {
            System.out.println("You do not teach " + subject + ", so you cannot update its marks.");
            return;
        }
        int marks = readInt("Enter marks for " + subject + " (0-100, or -1 to cancel): ", -1, 100);
        if (marks == -1) {
            System.out.println("Cancelled.");
            return;
        }
        saveMarks(student[0], subject, marks);
        System.out.println("Marks saved: " + subject + " = " + marks);
    }

    // Updates the marks line if it exists, otherwise adds a new line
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

    // Shows the teacher's own salary and its status
    static void showTeacherSalary(String teacherId) {
        System.out.println("\n===== Salary Status =====");
        String[] teacher = findRecord(TEACHERS, teacherId);
        System.out.println("Salary : Rs " + teacher[3]);
        System.out.println("Status : " + teacher[4]);
    }

    // ============================================================
    // SECTION 6: ADMIN SIDE
    // ============================================================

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

    static void adminMenu(String[] admin) {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Add a student");
            System.out.println("2. Add a teacher");
            System.out.println("3. Inspect fees");
            System.out.println("4. Inspect teacher salaries");
            System.out.println("5. Add a notice");
            System.out.println("6. Change PIN");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 6);
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    addTeacher();
                    break;
                case 3:
                    inspectFees();
                    break;
                case 4:
                    inspectSalaries();
                    break;
                case 5:
                    addNotice("Admin");
                    break;
                case 6:
                    changePin(ADMINS, admin[0], 2);
                    break;
                case 0:
                    return;
            }
        }
    }

    // Asks for subjects one by one. Returns them joined by ";" or null if none entered.
    static String readSubjects() {
        ArrayList<String> subjects = new ArrayList<String>();
        System.out.println("Enter subjects one by one (press Enter on an empty line when finished):");
        while (true) {
            String subject = cleanField(readText("Subject " + (subjects.size() + 1) + ": "));
            if (subject.isEmpty()) {
                break;
            }
            subjects.add(subject);
        }
        if (subjects.isEmpty()) {
            return null;
        }
        return String.join(";", subjects);
    }

    // Asks for a new 4-digit PIN. Returns null if the admin cancels with 0.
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
        String name = cleanField(readText("Name: "));
        String contact = cleanField(readText("Contact: "));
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
        int fee = readInt("Fee amount (Rs): ", 0, 10000000);

        appendLine(STUDENTS, roll + "," + name + "," + contact + "," + chosenClass + "," + pin);
        appendLine(SUBJECTS, roll + "," + subjects);
        appendLine(FEES, roll + "," + fee + ",UNPAID");
        System.out.println("Student added successfully.");
    }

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
        String name = cleanField(readText("Name: "));
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty. Teacher not added.");
            return;
        }
        String subjects = readSubjects();
        if (subjects == null) {
            System.out.println("At least one subject is needed. Teacher not added.");
            return;
        }
        int salary = readInt("Salary (Rs): ", 0, 10000000);
        String pin = readNewPin();
        if (pin == null) {
            return;
        }
        appendLine(TEACHERS, id + "," + name + "," + subjects + "," + salary + ",UNPAID," + pin);
        System.out.println("Teacher added successfully.");
    }

    // ---------- Fees ----------

    static void inspectFees() {
        while (true) {
            System.out.println("\n===== INSPECT FEES =====");
            System.out.println("1. View a student's fee status");
            System.out.println("2. See unpaid fees");
            System.out.println("3. Pay fees");
            System.out.println("4. Total fees received");
            System.out.println("5. Profit overview");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 5);
            switch (choice) {
                case 1:
                    viewStudentFee();
                    break;
                case 2:
                    showUnpaidFees();
                    break;
                case 3:
                    payFees();
                    break;
                case 4:
                    showFeesReceived();
                    break;
                case 5:
                    showProfit();
                    break;
                case 0:
                    return;
            }
        }
    }

    static void viewStudentFee() {
        String roll = readText("\nRoll number (0 to go back): ");
        if (roll.equals("0")) {
            return;
        }
        String[] fee = findRecord(FEES, roll);
        if (fee == null) {
            System.out.println("No fee record for this roll number.");
            return;
        }
        System.out.println("Student : " + studentName(roll));
        System.out.println("Amount  : Rs " + fee[1]);
        System.out.println("Status  : " + fee[2]);
    }

    static void showUnpaidFees() {
        System.out.println("\n===== Unpaid Fees =====");
        int count = 0;
        int totalDue = 0;
        for (String line : readLines(FEES)) {
            String[] parts = line.split(",", -1);
            if (parts[2].equalsIgnoreCase("UNPAID")) {
                System.out.println("Roll " + parts[0] + " - " + studentName(parts[0]) + " : Rs " + parts[1]);
                totalDue += toNumber(parts[1]);
                count++;
            }
        }
        if (count == 0) {
            System.out.println("No unpaid fees. Everyone has paid.");
            return;
        }
        System.out.println("-----------------------");
        System.out.println("Students with unpaid fees : " + count);
        System.out.println("Total amount due          : Rs " + totalDue);
    }

    static void payFees() {
        String roll = readText("\nRoll number to pay fees for (0 to go back): ");
        if (roll.equals("0")) {
            return;
        }
        String[] fee = findRecord(FEES, roll);
        if (fee == null) {
            System.out.println("No fee record for this roll number.");
            return;
        }
        if (fee[2].equalsIgnoreCase("PAID")) {
            System.out.println("This student's fee is already paid.");
            return;
        }
        System.out.println("Student : " + studentName(roll));
        System.out.println("Amount  : Rs " + fee[1]);
        if (confirm("Mark this fee as paid?")) {
            fee[2] = "PAID";
            updateRecord(FEES, roll, String.join(",", fee));
            System.out.println("Fee marked as paid.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    static int totalFeesReceived() {
        int total = 0;
        for (String line : readLines(FEES)) {
            String[] parts = line.split(",", -1);
            if (parts[2].equalsIgnoreCase("PAID")) {
                total += toNumber(parts[1]);
            }
        }
        return total;
    }

    static void showFeesReceived() {
        int received = totalFeesReceived();
        int pending = 0;
        for (String line : readLines(FEES)) {
            String[] parts = line.split(",", -1);
            if (parts[2].equalsIgnoreCase("UNPAID")) {
                pending += toNumber(parts[1]);
            }
        }
        System.out.println("\n===== Fees Summary =====");
        System.out.println("Total fees received : Rs " + received);
        System.out.println("Fees still pending  : Rs " + pending);
    }

    // ---------- Salaries ----------

    static void inspectSalaries() {
        while (true) {
            System.out.println("\n===== INSPECT TEACHER SALARIES =====");
            System.out.println("1. View a teacher's salary");
            System.out.println("2. See unpaid salaries");
            System.out.println("3. Pay salary");
            System.out.println("4. Total salaries paid");
            System.out.println("5. Profit overview");
            System.out.println("0. Go back");
            int choice = readInt("Enter choice: ", 0, 5);
            switch (choice) {
                case 1:
                    viewTeacherSalary();
                    break;
                case 2:
                    showUnpaidSalaries();
                    break;
                case 3:
                    paySalary();
                    break;
                case 4:
                    showSalariesPaid();
                    break;
                case 5:
                    showProfit();
                    break;
                case 0:
                    return;
            }
        }
    }

    static void viewTeacherSalary() {
        String id = readText("\nTeacher ID (0 to go back): ");
        if (id.equals("0")) {
            return;
        }
        String[] teacher = findRecord(TEACHERS, id);
        if (teacher == null) {
            System.out.println("No teacher with this ID.");
            return;
        }
        System.out.println("Teacher : " + teacher[1]);
        System.out.println("Salary  : Rs " + teacher[3]);
        System.out.println("Status  : " + teacher[4]);
    }

    static void showUnpaidSalaries() {
        System.out.println("\n===== Unpaid Salaries =====");
        int count = 0;
        int totalDue = 0;
        for (String line : readLines(TEACHERS)) {
            String[] parts = line.split(",", -1);
            if (parts[4].equalsIgnoreCase("UNPAID")) {
                System.out.println(parts[0] + " - " + parts[1] + " : Rs " + parts[3]);
                totalDue += toNumber(parts[3]);
                count++;
            }
        }
        if (count == 0) {
            System.out.println("All teachers have been paid.");
            return;
        }
        System.out.println("-----------------------");
        System.out.println("Teachers unpaid  : " + count);
        System.out.println("Total amount due : Rs " + totalDue);
    }

    static void paySalary() {
        String id = readText("\nTeacher ID to pay salary to (0 to go back): ");
        if (id.equals("0")) {
            return;
        }
        String[] teacher = findRecord(TEACHERS, id);
        if (teacher == null) {
            System.out.println("No teacher with this ID.");
            return;
        }
        if (teacher[4].equalsIgnoreCase("PAID")) {
            System.out.println("This teacher's salary is already paid.");
            return;
        }
        System.out.println("Teacher : " + teacher[1]);
        System.out.println("Salary  : Rs " + teacher[3]);
        if (confirm("Mark this salary as paid?")) {
            teacher[4] = "PAID";
            updateRecord(TEACHERS, id, String.join(",", teacher));
            System.out.println("Salary marked as paid.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    static int totalSalariesPaid() {
        int total = 0;
        for (String line : readLines(TEACHERS)) {
            String[] parts = line.split(",", -1);
            if (parts[4].equalsIgnoreCase("PAID")) {
                total += toNumber(parts[3]);
            }
        }
        return total;
    }

    static void showSalariesPaid() {
        int paid = totalSalariesPaid();
        int pending = 0;
        for (String line : readLines(TEACHERS)) {
            String[] parts = line.split(",", -1);
            if (parts[4].equalsIgnoreCase("UNPAID")) {
                pending += toNumber(parts[3]);
            }
        }
        System.out.println("\n===== Salaries Summary =====");
        System.out.println("Total salaries paid : Rs " + paid);
        System.out.println("Salaries pending    : Rs " + pending);
    }

    // ---------- Profit ----------

    static void showProfit() {
        int received = totalFeesReceived();
        int paid = totalSalariesPaid();
        int profit = received - paid;
        System.out.println("\n===== Profit Overview =====");
        System.out.println("Total fees received : Rs " + received);
        System.out.println("Total salaries paid : Rs " + paid);
        System.out.println("-----------------------------");
        if (profit >= 0) {
            System.out.println("Profit              : Rs " + profit);
        } else {
            System.out.println("Loss                : Rs " + (-profit));
        }
    }

    // ============================================================
    // SECTION 7: MAIN
    // ============================================================

    public static void main(String[] args) {
        setupFiles();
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
                case 1:
                    studentSide();
                    break;
                case 2:
                    teacherSide();
                    break;
                case 3:
                    adminSide();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
            }
        }
    }
}
