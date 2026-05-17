package model;

import java.time.LocalDate;

public class User {
    public enum Role { CUSTOMER, TELLER, ADMIN }

    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String nationalId;
    private String passwordHash;
    private Role role;
    private boolean locked;
    private int failedAttempts;

    public User(String userId, String fullName, String email, String phone,
                LocalDate dob, String nationalId, String passwordHash, Role role) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dob;
        this.nationalId = nationalId;
        this.passwordHash = passwordHash;
        this.role = role;
        this.locked = false;
        this.failedAttempts = 0;
    }

    public String getUserId()       { return userId; }
    public String getFullName()     { return fullName; }
    public String getEmail()        { return email; }
    public String getPhone()        { return phone; }
    public String getNationalId()   { return nationalId; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole()           { return role; }
    public boolean isLocked()       { return locked; }
    public int getFailedAttempts()  { return failedAttempts; }

    public void setPasswordHash(String h) { this.passwordHash = h; }
    public void setLocked(boolean b)      { this.locked = b; }
    public void incrementFailedAttempts() { this.failedAttempts++; }
    public void resetFailedAttempts()     { this.failedAttempts = 0; }

    @Override
    public String toString() {
        return "User[" + userId + ", " + fullName + ", " + role + ", locked=" + locked + "]";
    }
}
