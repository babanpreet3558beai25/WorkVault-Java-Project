# WorkVault - Architecture, Class Structure and Data Flow

## 1. Architecture overview

```text
User
 |\
 | \---- Browser UI (frontend HTML/CSS/JavaScript)
 |                 |
 |                 v
 |             WebServer.java (HTTP routes, sessions, API)
 |
 +------ Console UI: Main.java
                   |
                   v
             WorkVaultStore.java
              /      |       \
             v       v        v
         Employee   Note   KnowledgeFile
                   |
                   v
          FileStorage.java <----> CsvUtil.java
                   |
                   v
       data/employees.csv, notes.csv, files.csv
```

Both the console application and browser application use the same domain model and `WorkVaultStore`. `WebServer` serves the frontend and maps HTTP requests to application operations. The server uses a fixed thread pool so incoming HTTP requests can be handled by worker threads.

## 2. Class responsibilities
| Class | Responsibility |
|---|---|
| `Main` | Console menu, user interaction and application workflow |
| `WebServer` | Local HTTP server, static frontend delivery, API routing and sessions |
| `Employee` | Employee details, role and password credential fields |
| `Note` | Note data, sharing check and title-based `Comparable` ordering |
| `KnowledgeFile` | Metadata for a referenced knowledge file |
| `WorkVaultStore` | In-memory ArrayLists, ID generation, lookup and save/load coordination |
| `FileStorage` | Reads and writes employee, note and file records using character streams |
| `CsvUtil` | Escaping, joining and splitting stored record fields |
| `PasswordUtil` | Salt generation, password hashing and verification |
| `WorkVaultValidator` | Reusable required-field, email, password and numeric-ID validation |
| `WorkVaultReports` | Stream-based summary and concurrent read-only report |
| `WorkVaultSelfTest` | Lightweight repeatable tests for validation, sharing, sorting and reporting |

## 3. Package / source structure

The supplied application uses the Java default package and a flat `src` directory. This is retained to avoid breaking the existing simple compile commands and project integration. For a larger production project, classes could later be separated into `model`, `storage`, `service`, `validation`, `report` and `ui` packages.

```text
WorkVault_Java_Project/
|-- src/
|   |-- Main.java
|   |-- WebServer.java
|   |-- Employee.java
|   |-- Note.java
|   |-- KnowledgeFile.java
|   |-- WorkVaultStore.java
|   |-- FileStorage.java
|   |-- CsvUtil.java
|   |-- PasswordUtil.java
|   |-- WorkVaultValidator.java
|   |-- WorkVaultReports.java
|   `-- WorkVaultSelfTest.java
|-- frontend/
|-- data/
|-- documentation/
|-- run.bat
`-- run.sh
```

## 4. Data model

### Employee
- `id` - unique employee identifier (integer)
- `name` - employee name
- `email` - login identifier
- `department` - department name
- `role` - ADMIN or EMPLOYEE
- `passwordSalt`, `passwordHash` - salted password credential values

### Note
- `id` - unique note identifier
- `ownerId` - employee ID of the creator
- `title`, `content` - note heading and body
- `category` - category; values beginning with `COMPANY-` identify company knowledge
- `tags` - comma-separated search tags
- `sharedWith` - semicolon-separated employee IDs allowed to access the note

### KnowledgeFile
- `id` - unique file-record identifier
- `ownerId` - employee ID of the creator
- `fileName`, `fileType`, `category`, `filePath` - file metadata
- `sharedWith` - semicolon-separated employee IDs

### Relationships
- One Employee can own many Notes.
- One Employee can register many KnowledgeFile records.
- A Note can be shared with multiple Employees. This is represented by employee IDs in `sharedWith` in this prototype.

## 5. Data flow
1. The user submits data through the console or browser.
2. Input is checked; invalid values are rejected with a readable message.
3. The application creates or updates an object (`Employee`, `Note` or `KnowledgeFile`).
4. The object is added to or changed in the relevant `ArrayList` held by `WorkVaultStore`.
5. `WorkVaultStore.saveAll()` asks `FileStorage` to write the collections to local data files.
6. On a later run, `FileStorage` reads the files and rebuilds the in-memory collections.
7. Stream operations filter and sort accessible notes and create summary reports.

## 6. Concurrency
`WebServer` uses `Executors.newFixedThreadPool(4)` to process HTTP requests. Its shared store operations are synchronized at the request-handling boundary. `WorkVaultReports` also demonstrates concurrent read-only report tasks after taking collection snapshots. The snapshot avoids iterating directly over live mutable ArrayLists in those report tasks.

## 7. Persistence choice: File vs JDBC
This version uses file persistence. `FileStorage` reads/writes local CSV-style text files with `FileReader`, `FileWriter`, `BufferedReader`, `BufferedWriter` and try-with-resources. JDBC is not implemented and should be described in viva as a possible future upgrade, not as an existing feature. The CSV files are not relational tables and do not provide SQL transactions or database constraints.
