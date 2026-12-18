School Management System

A terminal-based school management system written in Java, in a single file (Main.java). It has three roles (Student, Teacher and Admin) and stores all data in plain text files, so it needs no database and no external libraries.

Features
Student
Log in with class, roll number and PIN
View assigned subjects
View results with total, percentage and grade
Check fee status
Read the notice board
Change PIN
Teacher
Log in with teacher ID and PIN
View own profile (ID, name, subjects)
Look up students by class and roll number
Check student marks
Update marks (only for subjects the teacher teaches)
Post notices
View own salary and payment status
Change PIN
Admin
Log in with admin ID and PIN
Add students (with subjects, PIN and fee amount)
Add teachers (with subjects, salary and PIN)
Fees: view a student's fee, list unpaid fees, mark fees as paid, see total received and pending
Salaries: view a teacher's salary, list unpaid salaries, mark salaries as paid, see total paid and pending
Profit/loss overview (fees received minus salaries paid)
Post notices
Change PIN
Requirements
Java JDK 8 or newer
How to Run
bash
javac Main.java
java Main

On the first run the program creates a data/ folder next to where you run it, filled with sample records.

Sample Login Credentials
Role	ID / Roll	PIN	Notes
Student	101	1111	Ali Khan, Class 9
Student	102	2222	Sara Ahmed, Class 9
Student	201	3333	Usman Raza, Class 10
Teacher	T1	1234	Mr. Hamza (Math, Physics)
Teacher	T2	5678	Ms. Ayesha (English, Chemistry)
Admin	A1	9999	Principal Malik

Students must select their own class before logging in. Each login allows 3 attempts. Enter 0 at any ID prompt to go back.

Data Files

All files are in the data/ folder, one record per line, with fields separated by commas.

File	Format
students.txt	roll,name,contact,class,pin
subjects.txt	roll,subject1;subject2;subject3
results.txt	roll,subject,marks
fees.txt	roll,amount,status (PAID or UNPAID)
teachers.txt	id,name,subject1;subject2,salary,salaryStatus,pin
admins.txt	id,name,pin
notices.txt	postedBy,notice text

To reset the system to its sample data, delete the data/ folder and run the program again.

Grading Scale
Percentage	Grade
80 and above	A
70 to 79	B
60 to 69	C
50 to 59	D
Below 50	F

Each subject is marked out of 100. The percentage is the average across all subjects that have marks.

Code Structure

Main.java is organised into sections:

File helpers: read, write, append, find and update records; first-run setup
Input and utilities: validated input, PIN and ID checks, grading
Shared methods: login, change PIN, notices, subjects, results, fee status
Student side
Teacher side
Admin side: user management, fees, salaries, profit
Main: the top-level menu loop
Validation Rules
Roll numbers and IDs cannot be empty, 0, or contain spaces, commas or semicolons
PINs must be exactly 4 digits
Commas and semicolons are removed from names, contacts, subjects and notices so they cannot break the file format
Marks must be 0 to 100
Limitations
PINs are stored in plain text, so this is a learning project and not suitable for real school data
Data files are edited directly, with no locking, so only one instance should run at a time
Class list is fixed to Class 6 to Class 10 (change the CLASSES array in the code to adjust it)
Fees and salaries are single amounts per person, with no payment history
