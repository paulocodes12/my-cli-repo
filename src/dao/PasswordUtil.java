package dao;

//IMPORTS (Java Cryptography, SecureRandom, Base64 encoding, and Key Specifications)
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    //HASHING CONSTANTS (PBKDF2-HMAC-SHA256 iterations and key bit length)
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    //HASH GENERATION & VERIFICATION METHODS (Creates and validates salt:hash strings)
    // Generates a random 16-byte salt and hashes a plain-text password into Base64 salt:hash format
    public static String hashPassword(String plainPassword) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = pbkdf2(plainPassword.toCharArray(), salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    // Compares a plain-text login password against a stored salt:hash value in constant time
    public static boolean verifyPassword(String plainPassword, String storedValue) {
        if (storedValue == null || !storedValue.contains(":")) return false;
        String[] parts = storedValue.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
        byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    //CRYPTOGRAPHIC KEY DERIVATION HELPER (Runs PBKDF2 key stretching)
    private static byte[] pbkdf2(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    //UTILITY ENTRY POINT (Generates sample password hashes for sql/schema.sql)
    public static void main(String[] args) {
        System.out.println("123 -> " + hashPassword("123"));
    }
}