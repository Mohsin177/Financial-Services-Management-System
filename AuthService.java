package service;

import model.User;
import security.SecurityUtils;

import java.time.LocalDate;
import java.util.*;

/**
 * Module 1 — User Authentication & Identity Management
 */
public class AuthService {

    private Map<String, User> users = new HashMap<>();       // email -> User
    private Map<String, User> usersById = new HashMap<>();   // userId -> User
    private User currentUser = null;
    private int userCounter = 1000;

    /** Register a new user */
    public String register(String fullName, String email, String phone,
                           String dob, String nationalId, String password, User.Role role) {

        if (!SecurityUtils.isValidEmail(email))
            return "ERROR: Invalid email format.";
        if (!SecurityUtils.isValidPhone(phone))
            return "ERROR: Phone must be 10-13 digits.";
        if (!SecurityUtils.isStrongPassword(password))
            return "ERROR: Password must be 8+ chars with uppercase and digit.";
        if (users.containsKey(email))
            return "ERROR: Email already registered.";

        LocalDate dateOfBirth;
        try { dateOfBirth = LocalDate.parse(dob); }
        catch (Exception e) { return "ERROR: Invalid date format. Use YYYY-MM-DD."; }

        String userId = "USR" + (++userCounter);
        String hash = SecurityUtils.hashPassword(password);
        User user = new User(userId, fullName, email, phone, dateOfBirth, nationalId, hash, role);
        users.put(email, user);
        usersById.put(userId, user);

        return "SUCCESS: User registered. ID = " + userId;
    }

    /** Login and start session */
    public String login(String email, String password) {
        User user = users.get(email);
        if (user == null)
            return "ERROR: No account found for " + email;
        if (user.isLocked())
            return "ERROR: Account is locked. Contact admin.";

        if (!SecurityUtils.verifyPassword(password, user.getPasswordHash())) {
            user.incrementFailedAttempts();
            int remaining = 5 - user.getFailedAttempts();
            if (user.getFailedAttempts() >= 5) {
                user.setLocked(true);
                return "ERROR: Too many failed attempts. Account LOCKED.";
            }
            return "ERROR: Wrong password. " + remaining + " attempt(s) left.";
        }

        user.resetFailedAttempts();
        currentUser = user;
        return "SUCCESS: Welcome, " + user.getFullName() + " [" + user.getRole() + "]";
    }

    /** Logout */
    public String logout() {
        if (currentUser == null) return "No active session.";
        String name = currentUser.getFullName();
        currentUser = null;
        return "Logged out. Goodbye, " + name + ".";
    }

    /** Reset password */
    public String resetPassword(String email, String nationalId, String newPassword) {
        User user = users.get(email);
        if (user == null) return "ERROR: User not found.";
        if (!user.getNationalId().equals(nationalId)) return "ERROR: National ID mismatch.";
        if (!SecurityUtils.isStrongPassword(newPassword))
            return "ERROR: Password too weak (8+ chars, uppercase, digit).";

        user.setPasswordHash(SecurityUtils.hashPassword(newPassword));
        user.setLocked(false);
        user.resetFailedAttempts();
        return "SUCCESS: Password reset for " + email;
    }

    /** Unlock a user (ADMIN only) */
    public String unlockUser(String targetEmail) {
        if (currentUser == null || currentUser.getRole() != User.Role.ADMIN)
            return "ERROR: Admin access required.";
        User target = users.get(targetEmail);
        if (target == null) return "ERROR: User not found.";
        target.setLocked(false);
        target.resetFailedAttempts();
        return "SUCCESS: Account unlocked for " + targetEmail;
    }

    public User getCurrentUser()    { return currentUser; }
    public User getUserById(String id) { return usersById.get(id); }
    public Collection<User> getAllUsers() { return users.values(); }

    public boolean isLoggedIn()     { return currentUser != null; }
    public boolean isAdmin()        { return isLoggedIn() && currentUser.getRole() == User.Role.ADMIN; }
    public boolean isTeller()       { return isLoggedIn() && currentUser.getRole() == User.Role.TELLER; }
}
