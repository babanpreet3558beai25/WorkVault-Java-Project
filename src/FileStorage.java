import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class FileStorage {
    private final File dataDirectory = new File("data");

    public FileStorage() {
        if (!dataDirectory.exists()) dataDirectory.mkdirs();
    }

    private File file(String name) {
        return new File(dataDirectory, name);
    }

    public void saveEmployees(List<Employee> employees) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file("employees.csv")))) {
            for (Employee e : employees) {
                writer.write(CsvUtil.join(String.valueOf(e.getId()), e.getName(), e.getEmail(),
                        e.getDepartment(), e.getRole(), e.getPasswordSalt(), e.getPasswordHash()));
                writer.newLine();
            }
        }
    }

    public void saveNotes(List<Note> notes) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file("notes.csv")))) {
            for (Note n : notes) {
                writer.write(CsvUtil.join(String.valueOf(n.getId()), String.valueOf(n.getOwnerId()),
                        n.getTitle(), n.getContent(), n.getCategory(), n.getTags(), n.getSharedWith()));
                writer.newLine();
            }
        }
    }

    public void saveKnowledgeFiles(List<KnowledgeFile> files) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file("files.csv")))) {
            for (KnowledgeFile f : files) {
                writer.write(CsvUtil.join(String.valueOf(f.getId()), String.valueOf(f.getOwnerId()),
                        f.getFileName(), f.getFileType(), f.getCategory(), f.getFilePath(), f.getSharedWith()));
                writer.newLine();
            }
        }
    }

    public void loadEmployees(List<Employee> employees) throws IOException {
        employees.clear();
        File f = file("employees.csv");
        if (!f.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> p = CsvUtil.split(line);
                if (p.size() >= 5) {
                    String salt = p.size() >= 6 ? p.get(5) : "";
                    String hash = p.size() >= 7 ? p.get(6) : "";
                    employees.add(new Employee(Integer.parseInt(p.get(0)), p.get(1), p.get(2),
                            p.get(3), p.get(4), salt, hash));
                }
            }
        }
    }

    public void loadNotes(List<Note> notes) throws IOException {
        notes.clear();
        File f = file("notes.csv");
        if (!f.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> p = CsvUtil.split(line);
                if (p.size() >= 7) {
                    notes.add(new Note(Integer.parseInt(p.get(0)), Integer.parseInt(p.get(1)),
                            p.get(2), p.get(3), p.get(4), p.get(5), p.get(6)));
                }
            }
        }
    }

    public void loadKnowledgeFiles(List<KnowledgeFile> files) throws IOException {
        files.clear();
        File f = file("files.csv");
        if (!f.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> p = CsvUtil.split(line);
                if (p.size() >= 7) {
                    files.add(new KnowledgeFile(Integer.parseInt(p.get(0)), Integer.parseInt(p.get(1)),
                            p.get(2), p.get(3), p.get(4), p.get(5), p.get(6)));
                }
            }
        }
    }

    public void exportNotes(List<Note> notes, String outputPath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write("id,ownerId,title,content,category,tags,sharedWith");
            writer.newLine();
            for (Note n : notes) {
                writer.write(csvCell(String.valueOf(n.getId())) + ","
                        + csvCell(String.valueOf(n.getOwnerId())) + ","
                        + csvCell(n.getTitle()) + "," + csvCell(n.getContent()) + ","
                        + csvCell(n.getCategory()) + "," + csvCell(n.getTags()) + ","
                        + csvCell(n.getSharedWith()));
                writer.newLine();
            }
        }
    }

    private String csvCell(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }
}
