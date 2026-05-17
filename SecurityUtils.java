package security;

import java.security.*;
import java.util.Base64;
import javax.crypto.Cipher;

/**
 * SecurityUtils - handles password hashing (SHA-256) and RSA encryption.
 */
public class SecurityUtils {

    private static KeyPair rsaKeyPair;

    static {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            rsaKeyPair = kpg.generateKeyPair();
        } catch (Exception e) {
            throw new RuntimeException("RSA init failed", e);
        }
    }

    /** Hash a password using SHA-256 */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /** Verify a plaintext password against its hash */
    public static boolean verifyPassword(String plain, String hash) {
        return hashPassword(plain).equals(hash);
    }

    /** Encrypt data using RSA public key */
    public static String rsaEncrypt(String data) {
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.ENCRYPT_MODE, rsaKeyPair.getPublic());
            byte[] encrypted = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            return "[ENCRYPTED]";
        }
    }

    /** Decrypt data using RSA private key */
    public static String rsaDecrypt(String encryptedData) {
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.DECRYPT_MODE, rsaKeyPair.getPrivate());
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
            return new String(decrypted);
        } catch (Exception e) {
            return "[DECRYPTION FAILED]";
        }
    }

    /** Mask account number: show only last 4 digits */
    public static String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 4) return "****";
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }

    /** Validate that input is not empty/null and passes basic sanity check */
    public static boolean isValidInput(String input) {
        return input != null && !input.trim().isEmpty() && input.length() <= 200;
    }

    /** Validate email format */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    /** Validate phone (10-13 digits) */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10,13}");
    }

    /** Validate password strength (min 8 chars, 1 digit, 1 uppercase) */
    public static boolean isStrongPassword(String password) {
        return password != null
            && password.length() >= 8
            && password.matches(".*[A-Z].*")
            && password.matches(".*[0-9].*");
    }
}
