import java.util.ArrayList;
import java.util.List;

public class WorkVaultStore {
    private final ArrayList<Employee> employees = new ArrayList<Employee>();
    private final ArrayList<Note> notes = new ArrayList<Note>();
    private final ArrayList<KnowledgeFile> files = new ArrayList<KnowledgeFile>();
    private final FileStorage storage = new FileStorage();

    public WorkVaultStore() {
        try {
            storage.loadEmployees(employees);
            storage.loadNotes(notes);
            storage.loadKnowledgeFiles(files);
        } catch (Exception e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }
    }

    public ArrayList<Employee> getEmployees() { return employees; }
    public ArrayList<Note> getNotes() { return notes; }
    public ArrayList<KnowledgeFile> getFiles() { return files; }

    public int nextEmployeeId() { return employees.stream().mapToInt(Employee::getId).max().orElse(0) + 1; }
    public int nextNoteId() { return notes.stream().mapToInt(Note::getId).max().orElse(0) + 1; }
    public int nextFileId() { return files.stream().mapToInt(KnowledgeFile::getId).max().orElse(0) + 1; }

    public void saveAll() {
        try {
            storage.saveEmployees(employees);
            storage.saveNotes(notes);
            storage.saveKnowledgeFiles(files);
        } catch (Exception e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    public Employee findEmployeeByEmail(String email) {
        return employees.stream().filter(e -> e.getEmail().equalsIgnoreCase(email)).findFirst().orElse(null);
    }

    public Employee findEmployeeById(int id) {
        return employees.stream().filter(e -> e.getId() == id).findFirst().orElse(null);
    }

    public Note findNoteById(int id) {
        return notes.stream().filter(n -> n.getId() == id).findFirst().orElse(null);
    }

    public KnowledgeFile findFileById(int id) {
        return files.stream().filter(f -> f.getId() == id).findFirst().orElse(null);
    }

    public void exportNotes(String path) throws Exception {
        storage.exportNotes(notes, path);
    }
}
