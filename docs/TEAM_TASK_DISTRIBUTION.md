# NucG4 – Team Task Distribution

## Project Information

- **Project:** NucG4 – Laboratory Management System
- **Institution:** Shaggar Institute of Technology
- **Programming Language:** Java
- **Development Team:** Five Members

## 1. Muhammed – Main Project and Integration

**Responsibility:** Main application structure, authentication, user interface, and project integration.

Assigned classes:
- `App.java`
- `AuthFrame.java`
- `MainFrame.java`
- `PasswordService.java`

## 2. Lemmessa – Equipment Management

**Responsibility:** Equipment information, equipment conditions, and inventory management.

Assigned classes:
- `Equipment.java`
- `EquipmentCondition.java`
- `LaboratoryEquipment.java`
- `InventoryManager.java`

## 3. Yonas – Borrowing Management

**Responsibility:** Borrower information, borrowing transactions, and equipment return status.

Assigned classes:
- `Borrower.java`
- `BorrowingRecord.java`
- `BorrowingStatus.java`
- `BorrowingManager.java`

## 4. Abdisa – Maintenance Management

**Responsibility:** Equipment maintenance records, fault reporting, and equipment condition support.

Assigned classes:
- `FaultReport.java`
- `MaintenanceRecord.java`
- `Equipment.java`
- `EquipmentCondition.java`

## 5. Adulmenan – Staff Management

**Responsibility:** Staff information, staff roles, and staff account management.

Assigned classes:
- `Staff.java`
- `StaffRole.java`
- `StaffManager.java`
- `StaffRepository.java`

## Contribution Guidelines

1. Each member is responsible for reviewing and understanding their assigned classes.
2. Members should document, improve, and test their assigned functionality.
3. Changes should preserve compatibility with the main application.
4. Members should use meaningful commit messages describing their actual work.
5. Team members should coordinate before changing shared classes.
6. The main application remains the central working project.

## Shared Class Coordination

`Equipment.java` and `EquipmentCondition.java` appear in both the Equipment and Maintenance assignments because both areas depend on them.

Members must coordinate changes to these shared classes to avoid conflicting versions.

## Repository Purpose

This repository contains selected Java source files organized by team responsibility to document and coordinate individual contributions. It is not a replacement for the complete working application.