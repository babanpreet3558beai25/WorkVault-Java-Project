import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * WebServer - NEW file that connects the HTML/CSS/JS frontend to the EXISTING WorkVault classes.
 *
 * It does not change any existing class. It simply creates a WorkVaultStore (the same class the
 * console app uses) and calls the same methods on Employee, Note, KnowledgeFile, PasswordUtil,
 * FileStorage and WorkVaultStore. It uses only the HTTP server that is built into the JDK
 * (com.sun.net.httpserver), so nothing needs to be installed.
 *
 * The server listens on 127.0.0.1 only (your own computer), default port 8080.
 *
 * NOTE: Main.java keeps its menu logic in private methods that read from the keyboard, so they
 * cannot be called from here. The few simple rules that live there (who can see a note, who can
 * edit it, password length) are therefore repeated in this file, with the same behaviour.
 */
public class WebServer {
    private static final String COOKIE = "WVSESSION";
    private static final Path FRONTEND = Paths.get("frontend").toAbsolutePath().normalize();
    private static final SecureRandom random = new SecureRandom();
    private static final Map<String, Integer> sessions = new HashMap<String, Integer>();
    private static WorkVaultStore store;

    /** An error that is sent to the browser as {"error": "..."} with an HTTP status code. */
    private static class ApiError extends RuntimeException {
        private static final long serialVersionUID = 1L;
        final int status;
        final boolean needsPassword;

        ApiError(int status, String message) {
            this(status, message, false);
        }

        ApiError(int status, String message, boolean needsPassword) {
            super(message);
            this.status = status;
            this.needsPassword = needsPassword;
        }
    }

    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0].trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number: " + args[0]);
                return;
            }
        }
        if (!Files.isDirectory(FRONTEND)) {
            System.out.println("Cannot find the 'frontend' folder at: " + FRONTEND);
            System.out.println("Please run this command from inside the WorkVault_Java_Project folder.");
            return;
        }

        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        } catch (BindException e) {
            System.out.println("Port " + port + " is already in use.");
            System.out.println("Use another port, for example: java -cp out WebServer 9090");
            return;
        }

        store = new WorkVaultStore();
        server.createContext("/api/", WebServer::handleApi);
        server.createContext("/", WebServer::handleStatic);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();

        System.out.println("==========================================");
        System.out.println("   WORKVAULT WEB FRONTEND IS RUNNING");
        System.out.println("   Open this address in your browser:");
        System.out.println("   http://localhost:" + port);
        System.out.println("   Press Ctrl + C here to stop the server.");
        System.out.println("==========================================");
        System.out.println("(Do not run the console Main app at the same time - both use the same data files.)");
    }

    // ------------------------------------------------------------------ static files

    private static void handleStatic(HttpExchange ex) throws IOException {
        try {
            if (!"GET".equals(ex.getRequestMethod())) {
                send(ex, 405, "text/plain; charset=utf-8", "Method not allowed".getBytes(StandardCharsets.UTF_8));
                return;
            }
            String path = ex.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            Path file = FRONTEND.resolve(path.substring(1)).normalize();
            if (!file.startsWith(FRONTEND) || !Files.isRegularFile(file)) {
                send(ex, 404, "text/plain; charset=utf-8", "404 - Page not found".getBytes(StandardCharsets.UTF_8));
                return;
            }
            send(ex, 200, contentType(file.getFileName().toString()), Files.readAllBytes(file));
        } catch (Exception e) {
            send(ex, 404, "text/plain; charset=utf-8", "404 - Page not found".getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String contentType(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".html")) return "text/html; charset=utf-8";
        if (n.endsWith(".css")) return "text/css; charset=utf-8";
        if (n.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (n.endsWith(".svg")) return "image/svg+xml";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".ico")) return "image/x-icon";
        if (n.endsWith(".json")) return "application/json; charset=utf-8";
        return "application/octet-stream";
    }

    // ------------------------------------------------------------------ API plumbing

    private static void handleApi(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            String path = ex.getRequestURI().getPath();
            Map<String, String> params = readParams(ex);

            if ("GET".equals(method) && path.equals("/api/export")) {
                byte[] csv;
                synchronized (store) {
                    csv = exportCsv(requireUser(ex));
                }
                ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"workvault-notes.csv\"");
                send(ex, 200, "text/csv; charset=utf-8", csv);
                return;
            }

            String json;
            synchronized (store) {
                json = route(ex, method, path, params);
            }
            send(ex, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
        } catch (ApiError e) {
            String json = "{\"error\":" + q(e.getMessage()) + (e.needsPassword ? ",\"needsPassword\":true" : "") + "}";
            send(ex, e.status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
            String json = "{\"error\":" + q("Server error: " + e.getMessage()) + "}";
            send(ex, 500, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String route(HttpExchange ex, String method, String path, Map<String, String> p) {
        if ("POST".equals(method) && path.equals("/api/register")) return register(p);
        if ("POST".equals(method) && path.equals("/api/login")) return login(ex, p);
        if ("POST".equals(method) && path.equals("/api/logout")) return logout(ex);

        Employee me = requireUser(ex);
        switch (method + " " + path) {
            case "GET /api/me": return employeeJson(me);
            case "GET /api/employees": return listEmployees();
            case "GET /api/notes": return listNotes(me, val(p, "q"));
            case "POST /api/notes": return createNote(me, p);
            case "POST /api/notes/update": return updateNote(me, p);
            case "POST /api/notes/delete": return deleteNote(me, p);
            case "POST /api/notes/share": return shareNote(me, p);
            case "GET /api/files": return listFiles(me);
            case "POST /api/files": return addFile(me, p);
            case "POST /api/password": return changePassword(me, p);
            default: throw new ApiError(404, "Unknown API request.");
        }
    }

    private static Map<String, String> readParams(HttpExchange ex) throws IOException {
        Map<String, String> params = new HashMap<String, String>();
        parseForm(ex.getRequestURI().getRawQuery(), params);
        if ("POST".equals(ex.getRequestMethod())) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = ex.getRequestBody()) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                    if (out.size() > 1_000_000) throw new ApiError(413, "Request is too large.");
                }
            }
            parseForm(new String(out.toByteArray(), StandardCharsets.UTF_8), params);
        }
        return params;
    }

    private static void parseForm(String text, Map<String, String> into) throws IOException {
        if (text == null || text.isEmpty()) return;
        for (String pair : text.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            String value = eq < 0 ? "" : pair.substring(eq + 1);
            into.put(URLDecoder.decode(key, "UTF-8"), URLDecoder.decode(value, "UTF-8"));
        }
    }

    /** Returns the trimmed value of a parameter (same trimming as the console's readText). */
    private static String val(Map<String, String> p, String key) {
        String v = p.get(key);
        return v == null ? "" : v.replace("\r\n", "\n").trim();
    }

    private static int parseId(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ApiError(400, "Please provide a valid number.");
        }
    }

    private static void send(HttpExchange ex, int status, String type, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        if (bytes.length == 0) {
            ex.sendResponseHeaders(status, -1);
        } else {
            ex.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
        ex.close();
    }

    // ------------------------------------------------------------------ sessions

    private static String sessionToken(HttpExchange ex) {
        List<String> headers = ex.getRequestHeaders().get("Cookie");
        if (headers == null) return null;
        for (String header : headers) {
            for (String part : header.split(";")) {
                String s = part.trim();
                if (s.startsWith(COOKIE + "=")) return s.substring(COOKIE.length() + 1);
            }
        }
        return null;
    }

    private static Employee requireUser(HttpExchange ex) {
        String token = sessionToken(ex);
        Integer id = token == null ? null : sessions.get(token);
        Employee employee = id == null ? null : store.findEmployeeById(id);
        if (employee == null) throw new ApiError(401, "Please log in.");
        return employee;
    }

    private static void startSession(HttpExchange ex, Employee employee) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        StringBuilder token = new StringBuilder();
        for (byte b : bytes) token.append(String.format("%02x", b));
        sessions.put(token.toString(), employee.getId());
        ex.getResponseHeaders().add("Set-Cookie", COOKIE + "=" + token + "; Path=/; HttpOnly; SameSite=Strict");
    }

    // ------------------------------------------------------------------ accounts

    private static String register(Map<String, String> p) {
        String name = val(p, "name");
        String email = val(p, "email");
        String department = val(p, "department");
        String password = val(p, "password");
        String confirm = val(p, "confirm");
        if (name.isEmpty() || email.isEmpty() || department.isEmpty()) {
            throw new ApiError(400, "Name, email and department are required.");
        }
        if (store.findEmployeeByEmail(email) != null) {
            throw new ApiError(409, "An employee with this email already exists.");
        }
        if (password.length() < 8) {
            throw new ApiError(400, "Password must contain at least 8 characters.");
        }
        if (!password.equals(confirm)) {
            throw new ApiError(400, "Passwords do not match.");
        }
        String role = store.getEmployees().isEmpty() ? "ADMIN" : "EMPLOYEE";
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        Employee employee = new Employee(store.nextEmployeeId(), name, email, department, role, salt, hash);
        store.getEmployees().add(employee);
        store.saveAll();
        return "{\"id\":" + employee.getId() + ",\"role\":" + q(role) + "}";
    }

    private static String login(HttpExchange ex, Map<String, String> p) {
        Employee employee = store.findEmployeeByEmail(val(p, "email"));
        if (employee == null) {
            throw new ApiError(401, "Employee not found. Please register first.");
        }
        if (!employee.hasPassword()) {
            // Same flow as the console: older accounts without a password must create one.
            String newPassword = val(p, "newPassword");
            if (newPassword.isEmpty()) {
                throw new ApiError(409, "This account was created in an older version and has no password yet. "
                        + "Set a new password to continue.", true);
            }
            if (newPassword.length() < 8) throw new ApiError(400, "Password must contain at least 8 characters.");
            if (!newPassword.equals(val(p, "confirm"))) throw new ApiError(400, "Passwords do not match.");
            String salt = PasswordUtil.generateSalt();
            employee.setPasswordCredentials(salt, PasswordUtil.hashPassword(newPassword, salt));
            store.saveAll();
        } else if (!PasswordUtil.verifyPassword(val(p, "password"), employee.getPasswordSalt(),
                employee.getPasswordHash())) {
            throw new ApiError(401, "Incorrect password. Please try again.");
        }
        startSession(ex, employee);
        return employeeJson(employee);
    }

    private static String logout(HttpExchange ex) {
        String token = sessionToken(ex);
        if (token != null) sessions.remove(token);
        ex.getResponseHeaders().add("Set-Cookie", COOKIE + "=; Path=/; Max-Age=0; HttpOnly; SameSite=Strict");
        return "{\"ok\":true}";
    }

    private static String changePassword(Employee me, Map<String, String> p) {
        if (!PasswordUtil.verifyPassword(val(p, "current"), me.getPasswordSalt(), me.getPasswordHash())) {
            throw new ApiError(400, "Current password is incorrect.");
        }
        String newPassword = val(p, "newPassword");
        if (newPassword.length() < 8) throw new ApiError(400, "Password must contain at least 8 characters.");
        if (!newPassword.equals(val(p, "confirm"))) throw new ApiError(400, "Passwords do not match.");
        String salt = PasswordUtil.generateSalt();
        me.setPasswordCredentials(salt, PasswordUtil.hashPassword(newPassword, salt));
        store.saveAll();
        return "{\"ok\":true}";
    }

    private static String listEmployees() {
        StringBuilder sb = new StringBuilder("{\"employees\":[");
        boolean first = true;
        for (Employee e : store.getEmployees()) {
            if (!first) sb.append(',');
            first = false;
            sb.append(employeeJson(e));
        }
        return sb.append("]}").toString();
    }

    /** Never includes the password salt or hash. */
    private static String employeeJson(Employee e) {
        return "{\"id\":" + e.getId() + ",\"name\":" + q(e.getName()) + ",\"email\":" + q(e.getEmail())
                + ",\"department\":" + q(e.getDepartment()) + ",\"role\":" + q(e.getRole()) + "}";
    }

    // ------------------------------------------------------------------ notes

    /** Same rule as Main.canView: owner, shared with me, or company knowledge. */
    private static boolean canView(Note note, Employee me) {
        return note.getOwnerId() == me.getId()
                || note.isSharedWith(me.getId())
                || (note.getCategory() != null && note.getCategory().startsWith("COMPANY-"));
    }

    private static Note ownedNote(Employee me, String idText) {
        Note note = store.findNoteById(parseId(idText));
        if (note == null || note.getOwnerId() != me.getId()) {
            throw new ApiError(404, "Note not found or you are not its owner.");
        }
        return note;
    }

    private static String listNotes(Employee me, String keyword) {
        String key = keyword.toLowerCase();
        List<Note> visible = store.getNotes().stream()
                .filter(n -> canView(n, me))
                .filter(n -> (n.getTitle() + " " + n.getContent() + " " + n.getCategory() + " " + n.getTags())
                        .toLowerCase().contains(key))
                .sorted(Comparator.comparing(Note::getTitle, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        StringBuilder sb = new StringBuilder("{\"notes\":[");
        for (int i = 0; i < visible.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(noteJson(visible.get(i), me));
        }
        return sb.append("]}").toString();
    }

    private static String noteJson(Note n, Employee me) {
        Employee owner = store.findEmployeeById(n.getOwnerId());
        boolean company = n.getCategory() != null && n.getCategory().startsWith("COMPANY-");
        return "{\"id\":" + n.getId()
                + ",\"ownerId\":" + n.getOwnerId()
                + ",\"ownerName\":" + q(owner == null ? "Unknown" : owner.getName())
                + ",\"title\":" + q(n.getTitle())
                + ",\"content\":" + q(n.getContent())
                + ",\"category\":" + q(n.getCategory())
                + ",\"tags\":" + q(n.getTags())
                + ",\"sharedWith\":" + sharedWithJson(n.getSharedWith())
                + ",\"owned\":" + (n.getOwnerId() == me.getId())
                + ",\"company\":" + company
                + ",\"sharedWithMe\":" + n.isSharedWith(me.getId()) + "}";
    }

    private static String sharedWithJson(String sharedWith) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        if (sharedWith != null && !sharedWith.trim().isEmpty()) {
            for (String idText : sharedWith.split(";")) {
                try {
                    Employee e = store.findEmployeeById(Integer.parseInt(idText.trim()));
                    if (e == null) continue;
                    if (!first) sb.append(',');
                    first = false;
                    sb.append("{\"id\":").append(e.getId()).append(",\"name\":").append(q(e.getName())).append('}');
                } catch (NumberFormatException ignored) {
                    // skip a malformed id
                }
            }
        }
        return sb.append(']').toString();
    }

    private static String createNote(Employee me, Map<String, String> p) {
        String title = val(p, "title");
        if (title.isEmpty()) throw new ApiError(400, "Title is required.");
        boolean company = "true".equals(val(p, "company"));
        String category = val(p, "category");
        Note note = new Note(store.nextNoteId(), me.getId(), title, val(p, "content"),
                company ? "COMPANY-" + category : category, val(p, "tags"), "");
        store.getNotes().add(note);
        store.saveAll();
        return "{\"id\":" + note.getId() + "}";
    }

    private static String updateNote(Employee me, Map<String, String> p) {
        Note note = ownedNote(me, val(p, "id"));
        String title = val(p, "title");
        if (title.isEmpty()) throw new ApiError(400, "Title is required.");
        String category = val(p, "category");
        // Keep a company-knowledge note a company-knowledge note when it is edited.
        if (note.getCategory() != null && note.getCategory().startsWith("COMPANY-")
                && !category.startsWith("COMPANY-")) {
            category = "COMPANY-" + category;
        }
        note.setTitle(title);
        note.setContent(val(p, "content"));
        note.setCategory(category);
        note.setTags(val(p, "tags"));
        store.saveAll();
        return "{\"ok\":true}";
    }

    private static String deleteNote(Employee me, Map<String, String> p) {
        Note note = ownedNote(me, val(p, "id"));
        store.getNotes().remove(note);
        store.saveAll();
        return "{\"ok\":true}";
    }

    private static String shareNote(Employee me, Map<String, String> p) {
        Note note = ownedNote(me, val(p, "id"));
        int targetId = parseId(val(p, "employeeId"));
        Employee target = store.findEmployeeById(targetId);
        if (target == null || targetId == me.getId()) throw new ApiError(400, "Invalid employee ID.");
        String existing = note.getSharedWith();
        if (!note.isSharedWith(targetId)) {
            note.setSharedWith(existing.isEmpty() ? String.valueOf(targetId) : existing + ";" + targetId);
        }
        store.saveAll();
        return "{\"ok\":true,\"name\":" + q(target.getName()) + "}";
    }

    /** Uses the existing FileStorage.exportNotes, but only for notes this employee is allowed to see. */
    private static byte[] exportCsv(Employee me) throws IOException {
        List<Note> visible = store.getNotes().stream().filter(n -> canView(n, me)).collect(Collectors.toList());
        Path temp = Files.createTempFile("workvault-export", ".csv");
        try {
            new FileStorage().exportNotes(visible, temp.toString());
            String text = new String(Files.readAllBytes(temp), Charset.defaultCharset());
            return ("\uFEFF" + text).getBytes(StandardCharsets.UTF_8);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    // ------------------------------------------------------------------ file records

    private static String listFiles(Employee me) {
        List<KnowledgeFile> visible = store.getFiles().stream()
                .filter(f -> f.getOwnerId() == me.getId() || f.isSharedWith(me.getId()))
                .collect(Collectors.toList());
        StringBuilder sb = new StringBuilder("{\"files\":[");
        for (int i = 0; i < visible.size(); i++) {
            KnowledgeFile f = visible.get(i);
            Employee owner = store.findEmployeeById(f.getOwnerId());
            if (i > 0) sb.append(',');
            sb.append("{\"id\":").append(f.getId())
                    .append(",\"ownerId\":").append(f.getOwnerId())
                    .append(",\"ownerName\":").append(q(owner == null ? "Unknown" : owner.getName()))
                    .append(",\"fileName\":").append(q(f.getFileName()))
                    .append(",\"fileType\":").append(q(f.getFileType()))
                    .append(",\"category\":").append(q(f.getCategory()))
                    .append(",\"filePath\":").append(q(f.getFilePath()))
                    .append(",\"sharedWith\":").append(sharedWithJson(f.getSharedWith()))
                    .append(",\"owned\":").append(f.getOwnerId() == me.getId())
                    .append('}');
        }
        return sb.append("]}").toString();
    }

    private static String addFile(Employee me, Map<String, String> p) {
        String name = val(p, "fileName");
        if (name.isEmpty()) throw new ApiError(400, "File name is required.");
        KnowledgeFile file = new KnowledgeFile(store.nextFileId(), me.getId(), name, val(p, "fileType"),
                val(p, "category"), val(p, "filePath"), "");
        store.getFiles().add(file);
        store.saveAll();
        return "{\"id\":" + file.getId() + "}";
    }

    // ------------------------------------------------------------------ JSON helper

    private static String q(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
        //this is new comment 
    }
}
