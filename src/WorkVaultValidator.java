/** Central input-validation helpers used by the WorkVault prototype. */
public final class WorkVaultValidator {
    private WorkVaultValidator() { }

    public static String required(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String email(String value) {
        String result = required(value, "Email");
        if (!result.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        return result;
    }

    public static String password(String value) {
        if (value == null || value.length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
        return value;
    }

    public static int positiveId(String value) {
        try {
            int id = Integer.parseInt(required(value, "ID"));
            if (id <= 0) throw new IllegalArgumentException("ID must be greater than zero.");
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a valid numeric ID.");
        }
    }
}
