package com.sit.labinventory.service;

import com.sit.labinventory.model.Borrower;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Manages borrower registration, retrieval, searching, and data persistence.
 */

public class BorrowerManager {

    private final BorrowerRepository repository;
    private final List<Borrower> borrowers;

    /**
     * Creates a borrower manager.
     *
     * @param repository repository used to store borrower records
     */
    
    public BorrowerManager(BorrowerRepository repository) {
        this.repository = repository;
        this.borrowers = new ArrayList<>();
    }

    /**
     * Registers a new borrower and saves the updated records.
     *
     * @param fullName borrower's full name
     * @param borrowerType student or staff
     * @param department department, programme, or class
     * @param email contact email address
     * @param phone contact telephone number
     * @return the newly registered borrower
     */
    public Borrower registerBorrower(
            String fullName,
            String borrowerType,
            String department,
            String email,
            String phone) {

        String borrowerId = "BRW-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase(Locale.ROOT);

        Borrower borrower = new Borrower(
                borrowerId,
                fullName,
                borrowerType,
                department,
                email,
                phone,
                LocalDate.now()
        );

        addBorrower(borrower);
        return borrower;
    }

    /**
     * Adds an existing borrower record.
     *
     * @param borrower borrower record to add
     */
    public void addBorrower(Borrower borrower) {
        if (borrower == null) {
            throw new IllegalArgumentException(
                    "Borrower record is required."
            );
        }

        boolean duplicateId = borrowers.stream()
                .anyMatch(existing -> existing.getBorrowerId()
                        .equalsIgnoreCase(borrower.getBorrowerId()));

        if (duplicateId) {
            throw new IllegalArgumentException(
                    "A borrower with this ID already exists."
            );
        }

        borrowers.add(borrower);
        saveData();
    }

    /**
     * Returns all registered borrowers.
     *
     * @return a copy of the borrower records
     */
    public List<Borrower> getAllBorrowers() {
        return new ArrayList<>(borrowers);
    }

    /**
     * Finds a borrower using their identifier.
     *
     * @param borrowerId borrower identifier
     * @return matching borrower, or null when not found
     */
    public Borrower findById(String borrowerId) {
        if (borrowerId == null || borrowerId.trim().isEmpty()) {
            return null;
        }

        return borrowers.stream()
                .filter(borrower -> borrower.getBorrowerId()
                        .equalsIgnoreCase(borrowerId.trim()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Searches borrower records by ID, name, type, department, email, or phone.
     *
     * @param keyword search text
     * @return matching borrower records
     */
    public List<Borrower> searchBorrowers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBorrowers();
        }

        String searchTerm = keyword.trim().toLowerCase(Locale.ROOT);

        return borrowers.stream()
                .filter(borrower ->
                        borrower.getBorrowerId().toLowerCase(Locale.ROOT)
                                .contains(searchTerm)
                        || borrower.getFullName().toLowerCase(Locale.ROOT)
                                .contains(searchTerm))
                .toList();
    }

    /**
     * Updates an existing borrower's details and saves the records.
     *
     * @param borrowerId identifier of the borrower to update
     * @param fullName updated full name
     * @param borrowerType updated borrower category
     * @param department updated department or class
     * @param email updated contact email
     * @param phone updated contact telephone number
     */
    public void updateBorrower(
            String borrowerId,
            String fullName,
            String borrowerType,
            String department,
            String email,
            String phone) {

        Borrower borrower = findById(borrowerId);

        if (borrower == null) {
            throw new IllegalArgumentException(
                    "Borrower record was not found."
            );
        }

        borrower.setFullName(fullName);
        borrower.setBorrowerType(borrowerType);
        borrower.setDepartment(department);
        borrower.setEmail(email);
        borrower.setPhone(phone);

        saveData();
    }
    /**
     * Loads borrower records from persistent storage.
     */    public void loadData() {
        try {
            borrowers.clear();
            borrowers.addAll(repository.load());
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException(
                    "Unable to load borrower records.",
                    exception
            );
        }
    }

    /**
     * Saves all current borrower records.
     */
    public void saveData() {
        try {
            repository.save(borrowers);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to save borrower records.",
                    exception
            );
        }
    }
}

