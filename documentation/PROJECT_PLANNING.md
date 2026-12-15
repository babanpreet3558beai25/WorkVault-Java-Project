# Unit VI - Guided Java Project: Planning and Working Prototype

## 1. Project definition

**Project name:** WorkVault - Personal Knowledge Base and Smart Notes Management System.

**Problem:** Employees create useful work notes, technical instructions, meeting records and process knowledge. When this information remains scattered or an employee leaves, other team members may not be able to find it. WorkVault provides one place to store personal notes, record knowledge-file locations and selectively share useful information.

**Objectives**
- Allow employees to register and log in.
- Create, view, update, delete and search notes.
- Keep personal notes private by default and allow their owner to share them.
- Store company knowledge notes that can be viewed by employees.
- Maintain file metadata (name, type, category and path).
- Preserve application records between runs using local CSV-style files.

**Scope / prototype limitations**
- This is an academic working prototype, not a production multi-user deployment.
- File records store metadata and paths; the application does not upload, preview or edit the referenced documents.
- Persistence is local file-based CSV-style storage. A relational database and JDBC driver are not part of this build.
- Authentication and sharing are demonstration-level features and require further security hardening before real company use.

## 2. Main actors
- **Employee:** registers, logs in, manages personal notes, searches accessible notes, adds file records and shares owned notes.
- **Administrator:** the first registered employee receives the ADMIN role. The current prototype does not implement a separate full administration console.

## 3. Use cases
| Use case | Actor | Main flow | Expected result |
|---|---|---|---|
| Register | Employee | Enter name, valid email, department and matching password | Employee record is saved; first employee is ADMIN |
| Login | Employee | Enter registered email and password | User session/current employee is established |
| Create note | Employee | Enter title, content, category and tags | Note is saved as personal knowledge |
| View/search notes | Employee | Open notes or search by keyword | Only owned, shared or company notes are shown |
| Update/delete note | Owner | Select an owned note and edit/delete it | Note is updated or removed from storage |
| Share note | Owner | Select another registered employee | Selected employee gains access to the note |
| Add file record | Employee | Enter file metadata and path | File reference is stored |
| Export notes | Employee | Enter an output CSV path | Notes are exported to a CSV file |
| View reports | Employee | Select project reports | Stream summary and concurrent count report are displayed |

## 4. Initial module and implementation plan
1. Define domain classes: `Employee`, `Note`, `KnowledgeFile`.
2. Implement in-memory collection storage with `WorkVaultStore`.
3. Implement local persistence with `FileStorage` and `CsvUtil`.
4. Implement application operations in `Main` and web API operations in `WebServer`.
5. Add validation, exception handling, reporting and test coverage.
6. Document the architecture, data flow, test evidence and viva walkthrough.

## 5. Collection and persistence decision
- `ArrayList<Employee>`, `ArrayList<Note>` and `ArrayList<KnowledgeFile>` are used because the prototype needs straightforward insertion, traversal, filtering and deletion.
- Java Streams are used for lookup, filtering, sorting, counting and reporting.
- Local CSV-style files (`employees.csv`, `notes.csv`, `files.csv`) are selected to keep the prototype lightweight and runnable without installing or configuring a database.
- JDBC is an alternative for a later database-backed version. It is deliberately not mixed into this build because there is no configured relational database or JDBC driver in the supplied project.
