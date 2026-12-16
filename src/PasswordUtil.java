import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public static String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String password, String saltText) {
        char[] passwordChars = password.toCharArray();
        byte[] salt = Base64.getDecoder().decode(saltText);
        PBEKeySpec spec = new PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Could not secure the password.", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verifyPassword(String enteredPassword, String salt, String savedHash) {
        if (salt == null || salt.isEmpty() || savedHash == null || savedHash.isEmpty()) return false;
        String enteredHash = hashPassword(enteredPassword, salt);
        return constantTimeEquals(enteredHash, savedHash);
    
    }
    // this is a commit
    //  this is new commit

    private static boolean constantTimeEquals(String first, String second) {
        if (first == null || second == null) return false;
        byte[] a = first.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] b = second.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (a.length != b.length) return false;
        int result = 0;
        for (int i = 0; i < a.length; i++) result |= a[i] ^ b[i];
        return result == 0;
    }
}
