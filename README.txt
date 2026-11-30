# WorkVault - Java Console Project

**Project:** Personal Knowledge Base & Smart Notes Management System  
**Technology:** Core Java (Java 8 or newer)  
**Database:** No SQL / MySQL / MariaDB database is used.

## What this starter project includes

- Employee registration and login with password verification. Passwords are stored as salted PBKDF2 hashes, not plain text.
- Change-password option after login.
- Employee profile basics and Employee/Admin roles.
- Personal notes: create, view, update, delete.
- Company knowledge notes.
- Note sharing with another registered employee.
- Search by title, content, category and tags.
- File records for Excel, code, PDF, documents and other files.
- File handling using character streams and try-with-resources.
- CSV-style local storage and CSV export.

## Important limitations of this first version

- This is a **console-based Java prototype**. HTML/CSS/JavaScript will be connected later.
- `ArrayList` and other collections hold data while the program runs. This project also saves basic records to local CSV files in the `data` folder so data can be loaded again after restart.
- File management currently stores file name, type, category and path. It does not preview or edit the contents of Excel, PDF or code files.
- Login uses email and password. Passwords are hashed with a random salt using Java PBKDF2. This is a learning prototype, not production-grade authentication. Password input is visible while typing in the basic VS Code terminal interface.
- Sharing and privacy are demonstration-level controls, not a secure multi-user company deployment.
- JDBC and relational SQL are syllabus concepts only in this version. No JDBC driver, database server, Maven or external library is required.

## Requirements

- JDK 8 or newer.
- VS Code is optional; any Java editor or terminal can run this project.
- No Maven, Gradle, Tomcat, MySQL or MariaDB required.

## Run in VS Code

1. Extract the ZIP file.
2. Open the extracted `WorkVault_Java_Project` folder in VS Code.
3. Open Terminal > New Terminal.
4. Check Java is installed:

   ```bash
   java -version
   javac -version
   ```

5. Compile all source files:

   **Windows PowerShell / Command Prompt**
   ```bash
   javac -d out src\*.java
   ```

   **macOS / Linux**
   ```bash
   javac -d out src/*.java
   ```

6. Run:

   ```bash
   java -cp out Main
   ```

You can also open `src/Main.java` and use the Run button if the Java Extension Pack is installed.

## Password and account notes

- Registration asks for a password and confirmation (minimum 8 characters).
- The application stores a random salt and PBKDF2 password hash in `data/employees.csv`; it does not store the original password.
- Login checks the entered password against the saved hash.
- A Change password option is available after login.
- If an old employee record exists without password fields, the first login prompts that employee to create a password.

## Where is the data stored?

When you run the application from the project folder, it creates/uses:

- `data/employees.csv`
- `data/notes.csv`
- `data/files.csv`

These files are local text files, not a relational database. Keep the `data` folder if you want to retain your saved sample records.

## Suggested first test

1. Register the first employee (this account gets the demo ADMIN role).
2. Register another employee.
3. Log in as the first employee.
4. Create a personal note.
5. Share the note with the second employee using their Employee ID.
6. Log out and log in as the second employee to view the shared note.
7. Use Change password from the employee menu whenever required.

## Syllabus mapping

| Syllabus area | Where demonstrated |
|---|---|
| OOP, classes, objects, encapsulation | `Employee.java`, `Note.java`, `KnowledgeFile.java` |
| Comparable | `Note implements Comparable<Note>` |
| Character streams and resource handling | `FileStorage.java` |
| CSV and collection import/export | `FileStorage.java`, `CsvUtil.java` |
| JDBC / SQL concepts | Explain theoretically in viva; no database connection in this build |

The standalone demo menu/classes for Collection Framework and Threading have intentionally been removed from this app version, as requested. These topics can be demonstrated later only where they support real application features.

## Note for the next development steps

This ZIP is a simple working base, not the final polished submission. We can add syllabus topics and improve modules gradually after compiling and testing this version.
