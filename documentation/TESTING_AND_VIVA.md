# WorkVault - Testing, Refinement and Viva Preparation

## 1. Validation and exception handling
- `WorkVaultValidator.required` rejects null, empty and whitespace-only required fields.
- `WorkVaultValidator.email` checks a basic email format before registration.
- `WorkVaultValidator.password` enforces the prototype's minimum eight-character password rule.
- `WorkVaultValidator.positiveId` checks numeric IDs and rejects zero/negative values.
- Numeric console input is protected by `NumberFormatException` handling in `Main.readInt`.
- File operations use `IOException` handling and try-with-resources so readers/writers are closed.
- The web layer converts expected request problems into HTTP error responses; unexpected errors are caught and returned as server errors.

## 2. Test evidence
Run the following commands from the project root after installing JDK 8 or newer:

```bash
javac -d out src/*.java
java -cp out WorkVaultSelfTest
```

The lightweight self-test suite checks:
1. Blank required input is rejected.
2. A valid email is accepted.
3. An invalid email is rejected.
4. A short password is rejected.
5. A zero ID is rejected.
6. Note sharing recognizes a selected employee ID.
7. Notes are ordered by title through `Comparable`.
8. Stream reporting separates personal and company notes correctly.

Expected successful result:

```text
[PASS] required field rejects blank input
[PASS] email validation accepts valid email
[PASS] email validation rejects invalid email
[PASS] password validation rejects short password
[PASS] positive ID rejects zero
[PASS] note sharing checks employee ID
[PASS] note sorting uses title
[PASS] stream report counts company notes

Test result: 8 passed, 0 failed.
```

These are repeatable unit-style checks for selected logic. They are not a claim that every browser workflow or every possible input has been exhaustively tested.

## 3. Manual integration test checklist
- [ ] Compile all Java files without errors.
- [ ] Start the app using `run.bat` (Windows) or `run.sh` (macOS/Linux) and open the printed localhost URL.
- [ ] Register the first employee and confirm that registration succeeds.
- [ ] Register a second employee using a different email.
- [ ] Log in and create a personal note.
- [ ] Create a company knowledge note and verify it is visible to another employee.
- [ ] Share a personal note with the second employee and verify access after logging in as that employee.
- [ ] Attempt to edit another employee's note and verify that the operation is refused.
- [ ] Search for a keyword in a title/content/tag.
- [ ] Add a file record and verify its metadata appears in the file list.
- [ ] Restart the app and verify saved records are loaded from the `data` folder.
- [ ] Open project reports and verify the counts are displayed.

## 4. Refinement performed in this milestone
- Added reusable validation methods rather than repeating all checks inline.
- Added a Stream-based report for employee, note, file and category counts.
- Added a concurrent read-only report using a snapshot and an ExecutorService.
- Added an automated self-test class for important validation and model behaviour.
- Added planning, architecture, data-flow, data-model and viva documentation.

## 5. Viva questions with short answers
**Q1. What problem does WorkVault solve?**  
It stores employee knowledge and notes in one place and supports controlled sharing so useful work information can be reused.

**Q2. Why did you use ArrayList?**  
ArrayList provides simple dynamic storage and supports traversal, insertion, removal and Stream operations for this prototype.

**Q3. How is data persisted?**  
WorkVaultStore coordinates FileStorage, which reads and writes local CSV-style files in the data folder.

**Q4. Is JDBC used?**  
No. This build uses file-based persistence. JDBC can be introduced later if a relational database is selected and configured.

**Q5. Where is Stream API used?**  
Streams are used for searching, filtering, sorting, counting and generating reports.

**Q6. Where is multithreading used?**  
WebServer uses a fixed thread pool to handle HTTP requests. The report module also runs independent read-only counts concurrently using snapshots.

**Q7. Why is a snapshot used in concurrent reporting?**  
It prevents report tasks from traversing the live mutable lists while application operations may change them.

**Q8. How are passwords stored?**  
The application stores a random salt and a PBKDF2 hash rather than storing the original password.

**Q9. What is the purpose of Comparable in Note?**  
It defines the natural ordering of Note objects by title, ignoring letter case.

**Q10. What are the current limitations?**  
The app is an academic prototype, uses local files rather than a database, stores file metadata rather than uploading files, and needs more security work before production use.

## 6. Code walkthrough order for viva
1. `Employee`, `Note`, `KnowledgeFile` - understand the model and encapsulation.
2. `WorkVaultStore` - explain collections, IDs and lookup operations.
3. `FileStorage` and `CsvUtil` - explain file persistence and character streams.
4. `Main` - explain registration, login and note operations.
5. `WebServer` - explain browser/API integration, sessions and request threads.
6. `WorkVaultValidator` - explain input validation and custom error messages.
7. `WorkVaultReports` - explain Stream API and concurrent report tasks.
8. `WorkVaultSelfTest` - explain how selected behaviours are checked.
