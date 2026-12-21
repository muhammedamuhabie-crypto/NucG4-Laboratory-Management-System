package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
  * This one Records the issue and return history of laboratory equipment.
 */
public class BorrowingRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String transactionId;
    private final String borrowerId;
    private final String assetId;
    private final LocalDate borrowedDate;
    private final LocalDate expectedReturnDate;
    private LocalDate actualReturnDate;
    private BorrowingStatus status;
    private final String issuedBy;
    private String returnedBy;

    /**
     * Creates a brand new equipment on borrowing transaction.
     *
     * @param transactionId unique transaction identifier
     * @param borrowerId registered borrower identifier
     * @param assetId equipment asset identifier
     * @param borrowedDate date equipment was issued
     * @param expectedReturnDate agreed return date
     * @param issuedBy staff member who issued the equipment
     */
    public BorrowingRecord(
            String transactionId,
            String borrowerId,
            String assetId,
            LocalDate borrowedDate,
            LocalDate expectedReturnDate,
            String issuedBy) {

        this.transactionId = requireText(transactionId, "Transaction ID");
        this.borrowerId = requireText(borrowerId, "Borrower ID");
        this.assetId = requireText(assetId, "Asset ID");
        this.borrowedDate = Objects.requireNonNull(
                borrowedDate, "Borrowing date is required."
        );
        this.expectedReturnDate = Objects.requireNonNull(
                expectedReturnDate, "Expected return date is required."
        );
        this.issuedBy = requireText(issuedBy, "Issuing staff member");

        if (expectedReturnDate.isBefore(borrowedDate)) {
            throw new IllegalArgumentException(
                    "Expected return date cannot be before the borrowing date."
            );
        }

        this.status = BorrowingStatus.BORROWED;
    }

    /**
     * Returns the transaction identifier.
     *
     * @return transaction identifier
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Returns the borrower identifier.
     *
     *  @return borrower identifier.
     */
    public String getBorrowerId() {
        return borrowerId;
    }

    /**
     * Returns the equipment asset identifier.
     *
     * @return asset identifier.
     */
    public String getAssetId() {
        return assetId;
    }

    /**
     * Returns the borrowing date.
     *
     * @return borrowing date.
     */
    public LocalDate getBorrowedDate() {
        return borrowedDate;
    }

    /**
     * Returns the expected return date.
     *
     * @return expected return date
     */
    public LocalDate getExpectedReturnDate() {
        return expectedReturnDate;
    }

    /**
     * Returns the actual equipment return date.
     *
     * @return actual return date, or null if equipment has not been returned.
     */
    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    /**
     * Returns the current transaction status.
     *
     * @return borrowing status
     */
    public BorrowingStatus getStatus() {
        return status;
    }

    /**
     * Returns the staff member who issued the equipment.
     *
     * @return issuing staff member.
     */
    public String getIssuedBy() {
        return issuedBy;
    }

    /**
     * Returns the staff member who recorded the return.
     *
     * @return returning staff member, or null if not returned.
     */
    public String getReturnedBy() {
        return returnedBy;
    }

    /**
     * Records the return of the borrowed equipment.
     *
     * @param returnDate actual return date.
     * @param staffName staff member recording the return
     */
    public void markAsReturned(LocalDate returnDate, String staffName) {
        if (status == BorrowingStatus.RETURNED) {
            throw new IllegalStateException(
                    "This equipment has already been returned."
            );
        }

        Objects.requireNonNull(returnDate, "Return date is required.");

        if (returnDate.isBefore(borrowedDate)) {
            throw new IllegalArgumentException(
                    "Return date cannot be before the borrowing date."
            );
        }

        this.actualReturnDate = returnDate;
        this.returnedBy = requireText(staffName, "Returning staff member");
        this.status = BorrowingStatus.RETURNED;
    }

    /**
     *  Validates & trims the required text value.
     *
     * @param value text to validate.
     * @param fieldName field name used in validation messages.
     * @return trimmed text.
     */
    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
