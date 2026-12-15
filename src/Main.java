import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static final WorkVaultStore store = new WorkVaultStore();
    private static Employee currentEmployee;

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("       WORKVAULT - JAVA CONSOLE APP");
        System.out.println(" Personal Knowledge Base & Smart Notes");
        System.out.println("==========================================");

        boolean running = true;
        while (running) {
            if (currentEmployee == null) {
                System.out.println("\n1. Employee Registration\n2. Employee Login\n0. Exit");
                int choice = readInt("Choose: ");
                switch (choice) {
                    case 1: register(); break;
                    case 2: login(); break;
                    case 0: running = false; break;
                    default: System.out.println("Please choose a valid option.");
                }
            } else {
                System.out.println("\nWelcome, " + currentEmployee.getName()
                        + " (" + currentEmployee.getRole() + ")");
                System.out.println("1. Create note\n2. View my notes and shared notes"
                        + "\n3. Update my note\n4. Delete my note\n5. Share my note"
                        + "\n6. Search notes\n7. Add a file record\n8. View accessible file records"
                        + "\n9. Add company knowledge note\n10. Export all notes to CSV"
                        + "\n11. View employee directory\n12. Change password\n13. Logout\n14. View project reports\n0. Exit");
                int choice = readInt("Choose: ");
                switch (choice) {
                    case 1: createNote(false); break;
                    case 2: viewNotes(); break;
                    case 3: updateNote(); break;
                    case 4: deleteNote(); break;
                    case 5: shareNote(); break;
                    case 6: searchNotes(); break;
                    case 7: addFileRecord(); break;
                    case 8: viewFiles(); break;
                    case 9: createNote(true); break;
                    case 10: exportNotes(); break;
                    case 11: viewEmployees(); break;
                    case 12: changePassword(); break;
                    case 13: currentEmployee = null; System.out.println("Logged out."); break;
                    case 14: viewProjectReports(); break;
                    case 0: running = false; break;
                    default: System.out.println("Please choose a valid option.");
                }
            }
        }
        store.saveAll();
        System.out.println("Data saved. Thank you for using WorkVault!");
    }

    private static void register() {
        System.out.println("\n--- Employee Registration ---");
        String name = readText("Name: ");
        String email;
        try { email = WorkVaultValidator.email(readText("Email: ")); }
        catch (IllegalArgumentException e) { System.out.println(e.getMessage()); return; }
        if (store.findEmployeeByEmail(email) != null) {
            System.out.println("An employee with this email already exists.");
            return;
        }
        String department = readText("Department: ");
        String password = readText("Create password (minimum 8 characters): ");
        try { WorkVaultValidator.password(password); }
        catch (IllegalArgumentException e) { System.out.println(e.getMessage() + " Registration cancelled."); return; }
        String confirmPassword = readText("Confirm password: ");
        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match. Registration cancelled.");
            return;
        }
        String role = store.getEmployees().isEmpty() ? "ADMIN" : "EMPLOYEE";
        String salt = PasswordUtil.generateSalt();
        String passwordHash = PasswordUtil.hashPassword(password, salt);
        Employee employee = new Employee(store.nextEmployeeId(), name, email, department, role,
                salt, passwordHash);
        store.getEmployees().add(employee);
        store.saveAll();
        System.out.println("Registration successful. Your Employee ID is " + employee.getId()
                + ". Your role is " + role + ".");
    }

    private static void login() {
        System.out.println("\n--- Employee Login ---");
        String email = readText("Registered email: ");
        Employee employee = store.findEmployeeByEmail(email);
        if (employee == null) {
            System.out.println("Employee not found. Please register first.");
            return;
        }
        if (!employee.hasPassword()) {
            System.out.println("This account was created in an older version and has no password yet.");
            System.out.println("Set a new password to continue.");
            String newPassword = readText("New password (minimum 8 characters): ");
            if (newPassword.length() < 8) {
                System.out.println("Password must contain at least 8 characters.");
                return;
            }
            String confirm = readText("Confirm new password: ");
            if (!newPassword.equals(confirm)) {
                System.out.println("Passwords do not match.");
                return;
            }
            String salt = PasswordUtil.generateSalt();
            employee.setPasswordCredentials(salt, PasswordUtil.hashPassword(newPassword, salt));
            store.saveAll();
            currentEmployee = employee;
            System.out.println("Password created. Login successful.");
            return;
        }
        String password = readText("Password: ");
        if (PasswordUtil.verifyPassword(password, employee.getPasswordSalt(), employee.getPasswordHash())) {
            currentEmployee = employee;
            System.out.println("Login successful.");
        } else {
            System.out.println("Incorrect password. Please try again.");
        }
    }

    private static void changePassword() {
        System.out.println("\n--- Change Password ---");
        String currentPassword = readText("Current password: ");
        if (!PasswordUtil.verifyPassword(currentPassword, currentEmployee.getPasswordSalt(),
                currentEmployee.getPasswordHash())) {
            System.out.println("Current password is incorrect.");
            return;
        }
        String newPassword = readText("New password (minimum 8 characters): ");
        if (newPassword.length() < 8) {
            System.out.println("Password must contain at least 8 characters.");
            return;
        }
        String confirm = readText("Confirm new password: ");
        if (!newPassword.equals(confirm)) {
            System.out.println("Passwords do not match.");
            return;
        }
        String salt = PasswordUtil.generateSalt();
        currentEmployee.setPasswordCredentials(salt, PasswordUtil.hashPassword(newPassword, salt));
        store.saveAll();
        System.out.println("Password changed successfully.");
    }

    private static void createNote(boolean companyKnowledge) {
        System.out.println(companyKnowledge ? "\n--- Add Company Knowledge ---" : "\n--- Create Personal Note ---");
        String title;
        String content;
        try {
            title = WorkVaultValidator.required(readText("Title: "), "Title");
            content = WorkVaultValidator.required(readText("Content: "), "Content");
        } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); return; }
        String category = readText("Category (Work/Meeting/Technical/Process/Other): ");
        String tags = readText("Tags (comma separated): ");
        Note note = new Note(store.nextNoteId(), currentEmployee.getId(), title, content,
                companyKnowledge ? "COMPANY-" + category : category, tags, "");
        store.getNotes().add(note);
        store.saveAll();
        System.out.println("Note saved with ID " + note.getId() + ".");
    }

    private static boolean canView(Note note) {
        return note.getOwnerId() == currentEmployee.getId()
                || note.isSharedWith(currentEmployee.getId())
                || (note.getCategory() != null && note.getCategory().startsWith("COMPANY-"));
    }

    private static void viewNotes() {
        System.out.println("\n--- Notes You Can Access ---");
        List<Note> visible = store.getNotes().stream().filter(Main::canView)
                .sorted().collect(Collectors.toList());
        if (visible.isEmpty()) System.out.println("No notes found.");
        else visible.forEach(System.out::println);
    }

    private static void updateNote() {
        int id = readInt("Enter your note ID to update: ");
        Note note = store.findNoteById(id);
        if (note == null || note.getOwnerId() != currentEmployee.getId()) {
            System.out.println("Note not found or you are not its owner.");
            return;
        }
        note.setTitle(readText("New title: "));
        note.setContent(readText("New content: "));
        note.setCategory(readText("New category: "));
        note.setTags(readText("New tags: "));
        store.saveAll();
        System.out.println("Note updated.");
    }

    private static void deleteNote() {
        int id = readInt("Enter your note ID to delete: ");
        Note note = store.findNoteById(id);
        if (note == null || note.getOwnerId() != currentEmployee.getId()) {
            System.out.println("Note not found or you are not its owner.");
            return;
        }
        store.getNotes().remove(note);
        store.saveAll();
        System.out.println("Note deleted.");
    }

    private static void shareNote() {
        int id = readInt("Enter your note ID to share: ");
        Note note = store.findNoteById(id);
        if (note == null || note.getOwnerId() != currentEmployee.getId()) {
            System.out.println("Note not found or you are not its owner.");
            return;
        }
        viewEmployees();
        int targetId = readInt("Enter employee ID to share with: ");
        Employee target = store.findEmployeeById(targetId);
        if (target == null || targetId == currentEmployee.getId()) {
            System.out.println("Invalid employee ID.");
            return;
        }
        String existing = note.getSharedWith();
        if (!note.isSharedWith(targetId)) {
            note.setSharedWith(existing.isEmpty() ? String.valueOf(targetId) : existing + ";" + targetId);
        }
        store.saveAll();
        System.out.println("Note shared with " + target.getName() + ".");
    }

    private static void searchNotes() {
        String keyword = readText("Search title, content, category or tags: ").toLowerCase();
        List<Note> results = store.getNotes().stream().filter(Main::canView)
                .filter(n -> (n.getTitle() + " " + n.getContent() + " "
                        + n.getCategory() + " " + n.getTags()).toLowerCase().contains(keyword))
                .sorted(Comparator.comparing(Note::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        if (results.isEmpty()) System.out.println("No matching notes found.");
        else results.forEach(System.out::println);
    }

    private static void addFileRecord() {
        System.out.println("\n--- Add File Record (stores file details, not file contents) ---");
        String name = readText("File name (e.g. project.xlsx): ");
        String type = readText("File type (Excel/Code/PDF/Document/Other): ");
        String category = readText("Category: ");
        String path = readText("File location/path: ");
        KnowledgeFile file = new KnowledgeFile(store.nextFileId(), currentEmployee.getId(),
                name, type, category, path, "");
        store.getFiles().add(file);
        store.saveAll();
        System.out.println("File record saved.");
    }

    private static void viewFiles() {
        List<KnowledgeFile> visible = store.getFiles().stream()
                .filter(f -> f.getOwnerId() == currentEmployee.getId()
                        || f.isSharedWith(currentEmployee.getId()))
                .collect(Collectors.toList());
        if (visible.isEmpty()) System.out.println("No accessible file records.");
        else visible.forEach(System.out::println);
        System.out.println("Note: this version organizes file information; it does not open or preview files.");
    }

    private static void exportNotes() {
        String path = readText("Export CSV path (example: data/my-notes.csv): ");
        try {
            store.exportNotes(path);
            System.out.println("Notes exported to " + path);
        } catch (Exception e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    private static void viewProjectReports() {
        WorkVaultReports reports = new WorkVaultReports();
        System.out.println(reports.createSummary(store.getEmployees(), store.getNotes(), store.getFiles()));
        System.out.println(reports.createConcurrentSummary(store.getEmployees(), store.getNotes(), store.getFiles()));
    }

    private static void viewEmployees() {
        System.out.println("\n--- Employee Directory ---");
        if (store.getEmployees().isEmpty()) System.out.println("No employees registered.");
        else store.getEmployees().forEach(System.out::println);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }
}
