import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/** Stream-based reporting and a small concurrent reporting example. */
public class WorkVaultReports {
    public String createSummary(List<Employee> employees, List<Note> notes,
                                List<KnowledgeFile> files) {
        long companyNotes = notes.stream()
                .filter(n -> n.getCategory() != null && n.getCategory().startsWith("COMPANY-"))
                .count();
        long personalNotes = notes.stream().filter(n -> !(
                n.getCategory() != null && n.getCategory().startsWith("COMPANY-"))).count();
        List<String> categories = notes.stream().map(Note::getCategory)
                .filter(c -> c != null && !c.trim().isEmpty()).distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.toList());

        return "\n========== WORKVAULT REPORT ==========\n"
                + "Total employees : " + employees.size() + "\n"
                + "Total notes     : " + notes.size() + "\n"
                + "Personal notes  : " + personalNotes + "\n"
                + "Company notes   : " + companyNotes + "\n"
                + "File records    : " + files.size() + "\n"
                + "Categories      : " + (categories.isEmpty() ? "None" : String.join(", ", categories))
                + "\n======================================\n";
    }

    /**
     * Demonstrates safe concurrent read-only reporting. A snapshot is created first so
     * report tasks do not iterate over the live collections while the app is changing them.
     */
    public String createConcurrentSummary(List<Employee> employees, List<Note> notes,
                                          List<KnowledgeFile> files) {
        final List<Employee> employeeSnapshot = new ArrayList<Employee>(employees);
        final List<Note> noteSnapshot = new ArrayList<Note>(notes);
        final List<KnowledgeFile> fileSnapshot = new ArrayList<KnowledgeFile>(files);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Long> employeeCount = () -> employeeSnapshot.stream().count();
            Callable<Long> noteCount = () -> noteSnapshot.stream().count();
            Future<Long> employeeResult = pool.submit(employeeCount);
            Future<Long> noteResult = pool.submit(noteCount);
            long employeesCount = employeeResult.get();
            long notesCount = noteResult.get();
            return "Concurrent report completed. Employees=" + employeesCount
                    + ", Notes=" + notesCount + ", File records=" + fileSnapshot.size();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return "Report interrupted. Please try again.";
        } catch (ExecutionException ex) {
            return "Report failed: " + ex.getCause().getMessage();
        } finally {
            pool.shutdown();
        }
    }
}
