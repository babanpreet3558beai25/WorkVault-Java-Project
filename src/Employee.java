public class Employee {
    private int id;
    private String name;
    private String email;
    private String department;
    private String role;
    private String passwordSalt;
    private String passwordHash;

    public Employee(int id, String name, String email, String department, String role,
                    String passwordSalt, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.role = role;
        this.passwordSalt = passwordSalt == null ? "" : passwordSalt;
        this.passwordHash = passwordHash == null ? "" : passwordHash;
    }

    // Supports older employee records that were created before password login was added.
    public Employee(int id, String name, String email, String department, String role) {
        this(id, name, email, department, role, "", "");
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getRole() { return role; }
    public String getPasswordSalt() { return passwordSalt; }
    public String getPasswordHash() { return passwordHash; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(String department) { this.department = department; }
    public void setRole(String role) { this.role = role; }
    public void setPasswordCredentials(String salt, String hash) {
        this.passwordSalt = salt;
        this.passwordHash = hash;
    }
    public boolean hasPassword() {
        return passwordSalt != null && !passwordSalt.isEmpty()
                && passwordHash != null && !passwordHash.isEmpty();
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + email + " | " + department + " | " + role;
    }
}
