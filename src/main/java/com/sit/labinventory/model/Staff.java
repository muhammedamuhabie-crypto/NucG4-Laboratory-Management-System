package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Stores the personal profile and account information of a NucG4 staff member.
 */
public class Staff implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String staffId;
    private String fullName;
    private LocalDate dateOfBirth;
    private String email;
    private String username;
    private String passwordHash;
    private String photoPath;
    private final StaffRole role;
    private boolean active;

    
    /**
     * Creates a staff account with its initial profile information.
     *
     * @param staffId unique staff identifier
     * @param fullName staff member's full name
     * @param dateOfBirth staff member's date of birth
     * @param email staff member's email address
     * @param username login username
     * @param passwordHash securely hashed password
     * @param photoPath location of the profile photograph
     * @param role staff role
     */
    public Staff(String staffId, String fullName, LocalDate dateOfBirth,
                 String email, String username, String passwordHash,
                 String photoPath, StaffRole role) {

        this.staffId = requireText(staffId, "Staff ID");
        this.fullName = requireText(fullName, "Full name");
        this.dateOfBirth = Objects.requireNonNull(dateOfBirth, "Date of birth is required.");
        this.email = requireText(email, "Email");
        this.username = requireText(username, "Username");
        this.passwordHash = requireText(passwordHash, "Password hash");
        this.photoPath = photoPath == null ? "" : photoPath.trim();
        this.role = Objects.requireNonNull(role, "Staff role is required.");
        this.active = true;

        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
    }

    /**
     * Returns the staff identifier.
     *
     * @return staff identifier
     */
    public String getStaffId() {
        return staffId;
    }

    /**
     * Returns the staff member's full name.
     *
     * @return full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Updates the staff member's full name.
     *
     * @param fullName updated full name
     */
    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    /**
     * Returns the staff member's date of birth.
     *
     * @return date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /**
     * Updates the staff member's date of birth.
     *
     * @param dateOfBirth updated date of birth
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        Objects.requireNonNull(dateOfBirth, "Date of birth is required.");

        if (dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }

        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Calculates the staff member's current age.
     *
     * @return age in completed years
     */
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /**
     * Returns the staff member's email address.
     *
     * @return email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Updates the staff member's email address.
     *
     * @param email updated email address
     */
    public void setEmail(String email) {
        this.email = requireText(email, "Email");
    }

    /**
     * Returns the login username.
     *
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Updates the login username.
     *
     * @param username updated username
     */
    public void setUsername(String username) {
        this.username = requireText(username, "Username");
    }

    /**
     * Returns the securely stored password hash.
     *
     * @return password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Replaces the stored password hash.
     *
     * @param passwordHash new password hash
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = requireText(passwordHash, "Password hash");
    }

    /**
     * Returns the profile photograph location.
     *
     * @return photograph path
     */
    public String getPhotoPath() {
        return photoPath;
    }

    /**
     * Updates the profile photograph location.
     *
     * @param photoPath updated photograph path
     */
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath == null ? "" : photoPath.trim();
    }

    /**
     * Returns the staff member's role.
     *
     * @return staff role
     */
    public StaffRole getRole() {
        return role;
    }

    /**
     * Checks whether the staff account is active.
     *
     * @return true when the account is active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Changes the account's active status of the account.
     *
     * @param active new account status
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Validates and trims a required text value.
     *
     * @param value text to validate
     * @param fieldName name used in validation messages
     * @return trimmed text
     */
    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }

        return value.trim();
    }
}
