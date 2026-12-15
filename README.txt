# WorkVault - Java Project

**Project:** Personal Knowledge Base & Smart Notes Management System  
**Technology:** Core Java (JDK 8 or newer), HTML, CSS and JavaScript frontend  
**Persistence:** Local CSV-style files (no JDBC/database configured)

## Features
- Employee registration and login with salted PBKDF2 password hashes.
- Personal notes: create, view, update, delete, share and search.
- Company knowledge notes and employee directory.
- File metadata records (name, type, category and path).
- ArrayList-based collection management and Stream-based filtering/sorting.
- Local file persistence and CSV export.
- Browser frontend served by the built-in Java HTTP server.
- Input validation, exception handling and a project reports menu.
- Concurrent HTTP request handling and concurrent read-only reporting.

## Run the browser application
**Windows:** double-click `run.bat`, or run it from Command Prompt.  
**macOS/Linux:** run `sh run.sh` from this folder.

Then open the localhost address printed in the terminal (normally `http://localhost:8080`). Stop the server with Ctrl+C.

## Run the console application
From this folder:

```bash
javac -d out src/*.java
java -cp out Main
```

## Run the self-tests

```bash
javac -d out src/*.java
java -cp out WorkVaultSelfTest
```

The included lightweight test suite currently checks eight validation, model and reporting behaviours. Expected result: `8 passed, 0 failed`.

## Data storage
The app creates/uses `data/employees.csv`, `data/notes.csv` and `data/files.csv`. Keep the `data` folder if you want to retain local sample records. These are local text files, not relational database tables.

## Important design decision
This project uses file-based persistence rather than JDBC. No SQL database, JDBC driver, Maven or external library is required. JDBC is documented as a possible future extension, not represented as an implemented feature.

## Project structure
- `src/` - Java source code
- `frontend/` - HTML, CSS and JavaScript UI
- `data/` - local saved records
- `documentation/` - Unit VI planning, architecture, data model, testing and viva notes

## Unit VI syllabus coverage
| Syllabus requirement | Project evidence |
|---|---|
| Project planning and problem definition | `documentation/PROJECT_PLANNING.md` |
| Use cases | `documentation/PROJECT_PLANNING.md` |
| Class/package structure | `documentation/ARCHITECTURE_AND_DATA_FLOW.md` (flat default package retained for compatibility) |
| Data model | `Employee.java`, `Note.java`, `KnowledgeFile.java` and architecture document |
| Collection/persistence choice | `WorkVaultStore.java`, `FileStorage.java`; file persistence selected instead of JDBC |
| Initial working module | Existing registration/login, notes and file-record modules |
| Core implementation and integration | `Main.java`, `WebServer.java`, `WorkVaultStore.java` |
| Collection-based logic | ArrayLists in `WorkVaultStore.java` |
| File persistence | `FileStorage.java`, `CsvUtil.java` |
| Stream-based reporting | `WorkVaultReports.java` and Main menu option 14 |
| Concurrency | `WebServer.java` fixed thread pool; concurrent report in `WorkVaultReports.java` |
| Validation and exception handling | `WorkVaultValidator.java`, `Main.java`, `WebServer.java`, `FileStorage.java` |
| Testing and refinement | `WorkVaultSelfTest.java`, `documentation/TESTING_AND_VIVA.md` |
| Documentation and viva | Files inside `documentation/` |

See `documentation/` for the detailed project explanation and viva preparation.
