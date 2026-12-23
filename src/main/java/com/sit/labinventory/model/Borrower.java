package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
  * Represents a student or staff member register ed as a laboratory borrower.
 */
public class Borrower implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String borrowerId;
    private String fullName;
    private String borrowerType;
    private String department;
    private String email;
    private String phone;
    private final LocalDate registrationDate;

    /**
     * Creates a borrower record.
     *
     *  @param borrowerId unique borrower identifier
     * @param fullName borrower's full name
     *  @param borrowerType student or staff
     * @param department department, programme, or class
     * @param email contact email address
     * @param phone contact telephone number
     * @param registrationDate date the borrower was registered
     */
    public Borrower(String borrowerId, String fullName, String borrowerType,
                    String department, String email, String phone,
                    LocalDate registrationDate) {
        this.borrowerId = requireText(borrowerId, "Borrower ID");
        this.fullName = requireText(fullName, "Full name");
        this.borrowerType = requireText(borrowerType, "Borrower type");
        this.department = requireText(department, "Department or class");
        this.email = email == null ? "" : email.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.registrationDate = Objects.requireNonNull(
                registrationDate, "Registration date is required."
        );
    }
 
    /**
     * Returns the borrower identifier.
     *
     * @return borrower identifier
     */
    public String getBorrowerId() {
        return borrowerId;
    }

    /**
     * Returns the borrower's full name.
     *
     * @return full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Updates the borrower's full name.
     *
     * @param fullName updated full name
     */
    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Full name");
    }

    /**
     * Returns the borrower category.
     *
     * @return student or staff
     */
    public String getBorrowerType() {
        return borrowerType;
    }

    /**
     * Updates the borrower category.
     *
     * @param borrowerType student or staff
     */
    public void setBorrowerType(String borrowerType) {
        this.borrowerType = requireText(borrowerType, "Borrower type");
    }

    /**
     * Returns the department, programme, or class.
     *
     * @return department or class
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Updates the department, programme, or class.
     *
     * @param department updated department or class
     */
    public void setDepartment(String department) {
        this.department = requireText(department, "Department or class");
    }

    /**
     * Returns the contact email address.
     *
     * @return email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Updates the contact email address.
     *
     * @param email updated email address
     */
    public void setEmail(String email) {
        this.email = email == null ? "" : email.trim();
    }

    /**
     * Returns the contact telephone number.
     *
     * @return telephone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Updates the contact telephone number.
     *
     * @param phone updated telephone number
     */
    public void setPhone(String phone) {
        this.phone = phone == null ? "" : phone.trim();
    }

    /**
     * Returns the registration date.
     *
     * @return registration date
     */
    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    /**
     * Validates and trims a required text value.
     *
     * @param value text to validate
     * @param fieldName field name used in validation messages
     * @return trimmed text
     */
    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}

