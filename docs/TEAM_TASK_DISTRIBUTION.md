# NucG4 – Team Task Distribution

## Project Information

- **Project:** NucG4 – Laboratory Management System
- **Institution:** Shaggar Institute of Technology
- **Programming Language:** Java
- **Development Team:** Five Members

## 1. Muhammed A. Muhabie – Main Project and Integration

**Responsibility:** Main application structure, authentication, user interface, inventory coordination, borrower management, safety-record integration, and integration of the main application.

Assigned classes:

- `App.java`
- `AuthFrame.java`
- `MainFrame.java`
- `PasswordService.java`
- `EquipmentDialog.java`
- `InventoryManager.java`
- `InventoryRepository.java`
- `Borrower.java`
- `BorrowerManager.java`
- `BorrowerRepository.java`
- `EmergencyReport.java`
- `UnrepairableDeclaration.java`
- `SafetyRecordManager.java`
- `SafetyRecordRepository.java`

## 2. Lamessa T. Halake – Equipment and Borrowing Management

**Responsibility:** Equipment models, equipment information, equipment conditions, and coordination of borrowing operations.

Assigned classes:

- `Equipment.java`
- `EquipmentCondition.java`
- `LaboratoryEquipment.java`
- `Dosimeter.java`
- `RadiationDetector.java`
- `BorrowingManager.java`

## 3. Yonas A. Aseme – Borrowing Records and Transaction Support

**Responsibility:** Borrowing transaction records, borrowing status, and borrowing data persistence.

Assigned classes:

- `BorrowingRecord.java`
- `BorrowingRepository.java`
- `BorrowingStatus.java`

## 4. Abdisa – Maintenance Management

**Responsibility:** Equipment maintenance records, fault reporting, and equipment condition support.

Assigned classes:

- `FaultReport.java`
- `MaintenanceRecord.java`
- `Equipment.java`
- `EquipmentCondition.java`

## 5. Abdulmenan M. Abadilbi – Staff Management

**Responsibility:** Staff information, staff roles, staff management, and staff account data access.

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
6. Each member should authenticate and commit their own work using their own GitHub account.
7. The main application remains the central working project.

## Shared Class Coordination

`Equipment.java` and `EquipmentCondition.java` are shared between the Equipment and Maintenance assignments because both areas depend on them.

Lamessa and Abdisa must coordinate changes to these shared classes to avoid conflicting versions.

The `UNREPAIRABLE` condition is also used by the Unrepairable Equipment functionality integrated into the main application. Changes to `EquipmentCondition.java` must therefore remain compatible with inventory management, maintenance, and borrowing operations.

## Repository Purpose

This repository contains the complete NucG4 Laboratory Management System, including its Java source code, resources, Maven configuration, and project documentation. The team task distribution document records the responsibilities assigned to each member.