package com.sit.labinventory.service;

import com.sit.labinventory.model.Staff;
import com.sit.labinventory.model.StaffRole;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Manages staff registration, authentication, and account permissions of the system.
 */
public class StaffManager {

    private final StaffRepository repository;
    private final PasswordService passwordService;
    private final List<Staff> staffAccounts;

    /**
     * Loads existing staff accounts from the supplied repository.
     *
     * @param repository staff account repository
     * @param passwordService password hashing and verification service
     */
    public StaffManager(StaffRepository repository, PasswordService passwordService) {
        this.repository = repository;
        this.passwordService = passwordService;
        this.staffAccounts = new ArrayList<>();

        loadData();
    }

    /**
     * Creates the first Director account during initial application setup.
     *
     * @param fullName Director's full name
     * @param dateOfBirth Director's date of birth
     * @param email Director's email address
     * @param username Director's login username
     * @param password Director's password
     * @param photoPath profile photograph location
     * @return newly created Director account
     */
    public Staff createInitialDirector(String fullName, LocalDate dateOfBirth,
                                       String email, String username,
                                       char[] password, String photoPath) {
        if (!staffAccounts.isEmpty()) {
            throw new IllegalStateException(
                    "The initial Director account has already been created."
            );
        }

        validateStaffDetails(fullName, dateOfBirth, email, username, password);

        String passwordHash = passwordService.hashPassword(password);

        Staff director = new Staff(
                createStaffId(),
                fullName,
                dateOfBirth,
                email.trim(),
                username.trim(),
                passwordHash,
                photoPath,
                StaffRole.DIRECTOR
        );

        staffAccounts.add(director);

        try {
            saveData();
        } catch (IllegalStateException exception) {
            staffAccounts.remove(director);
            throw exception;
        }

        return director;
    }

    /**
     * Registers a Faculty member when the requesting account is an active Director.
     *
     * @param directorId identifier of the requesting Director
     * @param fullName Faculty member's full name
     * @param dateOfBirth Faculty member's date of birth
     * @param email Faculty member's email address
     * @param username Faculty login username
     * @param password Faculty password
     * @param photoPath profile photograph location
     * @return newly registered Faculty account
     */
    public Staff registerFaculty(String directorId, String fullName,
                                 LocalDate dateOfBirth, String email,
                                 String username, char[] password,
                                 String photoPath) {
        requireDirector(directorId);
        validateStaffDetails(fullName, dateOfBirth, email, username, password);

        String passwordHash = passwordService.hashPassword(password);

        Staff faculty = new Staff(
                createStaffId(),
                fullName,
                dateOfBirth,
                email.trim(),
                username.trim(),
                passwordHash,
                photoPath,
                StaffRole.FACULTY
        );

        staffAccounts.add(faculty);

        try {
            saveData();
        } catch (IllegalStateException exception) {
            staffAccounts.remove(faculty);
            throw exception;
        }

        return faculty;
    }

    /**
     * Authenticates an active staff account.
     *
     * @param username login username
     * @param password entered password
     * @return authenticated staff member, or null when authentication fails
     */
    public Staff authenticate(String username, char[] password) {
        if (username == null || password == null) {
            return null;
        }

        Staff staff = findByUsername(username.trim());

        if (staff == null || !staff.isActive()) {
            return null;
        }

        return passwordService.verifyPassword(password, staff.getPasswordHash())
                ? staff : null;
    }

    /**
     * Returns the Faculty directory to an authenticated Director.
     *
     * @param directorId requesting Director's identifier
     * @return Faculty accounts
     */
    public List<Staff> getFacultyMembers(String directorId) {
        requireDirector(directorId);

        return staffAccounts.stream()
                .filter(staff -> staff.getRole() == StaffRole.FACULTY)
                .toList();
    }

    /**
     * Finds a staff account using its unique identifier.
     *
     * @param staffId staff identifier
     * @return matching staff member, or null when not found
     */
    public Staff findById(String staffId) {
        if (staffId == null) {
            return null;
        }

        return staffAccounts.stream()
                .filter(staff -> staff.getStaffId().equalsIgnoreCase(staffId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks whether the initial staff account has been created.
     *
     * @return true when at least one staff account exists
     */
    public boolean hasAccounts() {
        return !staffAccounts.isEmpty();
    }

    /**
     * Loads staff accounts from persistent storage.
     */
    private void loadData() {
        try {
            staffAccounts.clear();
            staffAccounts.addAll(repository.load());
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException(
                    "Staff accounts could not be loaded.", exception
            );
        }
    }

    /**
     * Saves all staff accounts.
     */
    private void saveData() {
        try {
            repository.save(staffAccounts);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Staff accounts could not be saved.", exception
            );
        }
    }

    /**
     * Confirms that the requesting account is an active Director.
     *
     * @param directorId requesting staff identifier
     */
    private void requireDirector(String directorId) {
        Staff director = findById(directorId);

        if (director == null
                || director.getRole() != StaffRole.DIRECTOR
                || !director.isActive()) {
            throw new SecurityException(
                    "Only an active Director can perform this operation."
            );
        }
    }

    /**
     * Validates the information required to create a staff account.
     *
     * @param fullName staff member's full name
     * @param dateOfBirth date of birth
     * @param email email address
     * @param username login username
     * @param password password characters
     */
    private void validateStaffDetails(String fullName, LocalDate dateOfBirth,
                                      String email, String username,
                                      char[] password) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a valid date of birth.");
        }

        if (email == null
                || !email.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        if (username == null
                || !username.trim().matches("[A-Za-z0-9._-]{3,30}")) {
            throw new IllegalArgumentException(
                    "Username must contain 3 to 30 letters, numbers, dots, underscores or hyphens."
            );
        }

        if (password == null || password.length < 10) {
            throw new IllegalArgumentException(
                    "Password must contain at least 10 characters."
            );
        }

        String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        boolean duplicate = staffAccounts.stream().anyMatch(staff ->
                staff.getUsername().toLowerCase(Locale.ROOT).equals(normalizedUsername)
                || staff.getEmail().toLowerCase(Locale.ROOT).equals(normalizedEmail)
        );

        if (duplicate) {
            throw new IllegalArgumentException(
                    "This username or email address is already registered."
            );
        }
    }

    /**
     * Finds a staff account using its username without case sensitivity.
     *
     * @param username username to search for
     * @return matching account, or null when not found
     */
    private Staff findByUsername(String username) {
        return staffAccounts.stream()
                .filter(staff -> staff.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    /**
     * Generates a unique staff identifier.
     *
     * @return generated staff identifier
     */
    private String createStaffId() {
        return "STF-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
