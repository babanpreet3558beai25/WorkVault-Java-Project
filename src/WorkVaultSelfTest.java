import java.util.ArrayList;
import java.util.List;

/** Lightweight tests; run separately from the application using: java -cp out WorkVaultSelfTest */
public class WorkVaultSelfTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        test("required field rejects blank input", () -> {
            try { WorkVaultValidator.required("  ", "Title"); return false; }
            catch (IllegalArgumentException expected) { return true; }
        });
        test("email validation accepts valid email", () ->
                "student@example.com".equals(WorkVaultValidator.email("student@example.com")));
        test("email validation rejects invalid email", () -> {
            try { WorkVaultValidator.email("invalid-email"); return false; }
            catch (IllegalArgumentException expected) { return true; }
        });
        test("password validation rejects short password", () -> {
            try { WorkVaultValidator.password("abc"); return false; }
            catch (IllegalArgumentException expected) { return true; }
        });
        test("positive ID rejects zero", () -> {
            try { WorkVaultValidator.positiveId("0"); return false; }
            catch (IllegalArgumentException expected) { return true; }
        });
        test("note sharing checks employee ID", () ->
                new Note(1, 10, "Title", "Body", "Work", "java", "12;13")
                        .isSharedWith(12));
        test("note sorting uses title", () -> {
            Note a = new Note(1, 1, "Alpha", "", "Work", "", "");
            Note b = new Note(2, 1, "Beta", "", "Work", "", "");
            return a.compareTo(b) < 0;
        });
        test("stream report counts company notes", () -> {
            List<Employee> employees = new ArrayList<Employee>();
            employees.add(new Employee(1, "Test", "test@example.com", "IT", "ADMIN"));
            List<Note> notes = new ArrayList<Note>();
            notes.add(new Note(1, 1, "A", "", "COMPANY-Process", "", ""));
            notes.add(new Note(2, 1, "B", "", "Work", "", ""));
            String report = new WorkVaultReports().createSummary(employees, notes,
                    new ArrayList<KnowledgeFile>());
            return report.contains("Company notes   : 1") && report.contains("Personal notes  : 1");
        });

        System.out.println("\nTest result: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    private static void test(String name, Check check) {
        try {
            if (check.run()) { passed++; System.out.println("[PASS] " + name); }
            else { failed++; System.out.println("[FAIL] " + name); }
        } catch (Exception ex) {
            failed++;
            System.out.println("[FAIL] " + name + " - " + ex.getMessage());
        }
    }

    private interface Check { boolean run() throws Exception; }
}
