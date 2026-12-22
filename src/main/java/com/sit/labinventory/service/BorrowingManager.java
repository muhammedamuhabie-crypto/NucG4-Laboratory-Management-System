package com.sit.labinventory.service;

import com.sit.labinventory.model.Borrower;
import com.sit.labinventory.model.BorrowingRecord;
import com.sit.labinventory.model.BorrowingStatus;
import com.sit.labinventory.model.Equipment;
import com.sit.labinventory.model.EquipmentCondition;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Manages equipment borrowing transactions and return history of the users.
 */

public class BorrowingManager {

    private final BorrowingRepository repository;
    private final InventoryManager inventoryManager;
    private final BorrowerManager borrowerManager;
    private final List<BorrowingRecord> borrowingRecords;

    /**
     * Creates a borrowing manager connected to the required services.
     *
     * @param repository borrowing record repository
     * @param inventoryManager equipment inventory manager
     * @param borrowerManager borrower directory manager
     */
    
    public BorrowingManager(
            BorrowingRepository repository,
            InventoryManager inventoryManager,
            BorrowerManager borrowerManager) {

        if (repository == null || inventoryManager == null
                || borrowerManager == null) {
            throw new IllegalArgumentException(
                    "Borrowing manager dependencies are required."
            );
        }

        this.repository = repository;
        this.inventoryManager = inventoryManager;
        this.borrowerManager = borrowerManager;
        this.borrowingRecords = new ArrayList<>();
    }

    /**
     * Issues equipment to a registered borrower.
     *
     * @param borrowerId registered borrower identifier
     * @param assetId equipment asset identifier
     * @param borrowedDate date equipment is issued
     * @param expectedReturnDate agreed return date
     * @param issuedBy staff member issuing the equipment
     * @return newly created borrowing transaction
     */
    public BorrowingRecord issueEquipment(
            String borrowerId,
            String assetId,
            LocalDate borrowedDate,
            LocalDate expectedReturnDate,
            String issuedBy) {

        Borrower borrower = borrowerManager.findById(borrowerId);

        if (borrower == null) {
            throw new IllegalArgumentException(
                    "The selected borrower could not be found."
            );
        }

        Equipment equipment = inventoryManager.findEquipment(assetId);

        if (equipment == null) {
            throw new IllegalArgumentException(
                    "The selected equipment could not be found."
            );
        }

        if (equipment.getCondition() != EquipmentCondition.OPERATIONAL) {
            throw new IllegalStateException(
                    "Only operational equipment can be issued."
            );
        }

        if (isCurrentlyBorrowed(assetId)) {
            throw new IllegalStateException(
                    "This equipment already has an active borrowing record."
            );
        }

        BorrowingRecord record = new BorrowingRecord(
                "LOAN-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase(),
                borrower.getBorrowerId(),
                equipment.getAssetId(),
                borrowedDate,
                expectedReturnDate,
                issuedBy
        );

        List<BorrowingRecord> updatedRecords =
                new ArrayList<>(borrowingRecords);
        updatedRecords.add(record);

        saveRecords(updatedRecords);
        borrowingRecords.add(record);

        return record;
    }

    /**
     * Records the return of an active borrowing transaction.
     *
     * @param transactionId borrowing transaction identifier
     * @param returnDate actual return date
     * @param returnedBy staff member recording the return
     * @return updated borrowing transaction
     */
    public BorrowingRecord markAsReturned(
            String transactionId,
            LocalDate returnDate,
            String returnedBy) {

        BorrowingRecord record = findByTransactionId(transactionId);

        if (record == null) {
            throw new IllegalArgumentException(
                    "The borrowing transaction could not be found."
            );
        }

        if (record.getStatus() == BorrowingStatus.RETURNED) {
            throw new IllegalStateException(
                    "This equipment has already been returned."
            );
        }

        record.markAsReturned(returnDate, returnedBy);

        try {
            repository.save(borrowingRecords);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "The equipment return could not be saved.",
                    exception
            );
        }

        return record;
    }

    /**
     * Checks whether equipment currently has an active borrowing transaction.
     *
     * @param assetId equipment asset identifier
     * @return true if the equipment is currently borrowed
     */
    public boolean isCurrentlyBorrowed(String assetId) {
        if (assetId == null || assetId.trim().isEmpty()) {
            return false;
        }

        return borrowingRecords.stream().anyMatch(record ->
                record.getAssetId().equalsIgnoreCase(assetId.trim())
                        && record.getStatus() == BorrowingStatus.BORROWED
        );
    }

    /**
     * Finds a borrowing transaction by its identifier.
     *
     * @param transactionId transaction identifier
     * @return matching transaction, or null if not found
     */
    public BorrowingRecord findByTransactionId(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            return null;
        }

        return borrowingRecords.stream()
                .filter(record -> record.getTransactionId()
                        .equalsIgnoreCase(transactionId.trim()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns all borrowing transactions.
     *
     * @return copy of all borrowing transactions
     */
    public List<BorrowingRecord> getAllBorrowings() {
        return new ArrayList<>(borrowingRecords);
    }

    /**
     * Returns the borrowing history of a specific borrower.
     *
     * @param borrowerId borrower identifier
     * @return matching borrowing transactions
     */
    public List<BorrowingRecord> getBorrowingHistory(String borrowerId) {
        if (borrowerId == null || borrowerId.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<BorrowingRecord> history = new ArrayList<>();

        for (BorrowingRecord record : borrowingRecords) {
            if (record.getBorrowerId().equalsIgnoreCase(borrowerId.trim())) {
                history.add(record);
            }
        }

        return history;
    }

    /**
     * Loads borrowing transactions from persistent storage.
     */
    public void loadData() {
        try {
            borrowingRecords.clear();
            borrowingRecords.addAll(repository.load());
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException(
                    "Borrowing records could not be loaded.",
                    exception
            );
        }
    }

    /**
     * Saves borrowing transactions to persistent storage.
     */
    public void saveData() {
        saveRecords(borrowingRecords);
    }

    /**
     * Saves a supplied list of borrowing transactions.
     *
     * @param records transactions to save
     */
    private void saveRecords(List<BorrowingRecord> records) {
        try {
            repository.save(records);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Borrowing records could not be saved.",
                    exception
            );
        }
    }
}
