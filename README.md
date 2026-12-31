# NucG4 – Laboratory Management System

A Java Swing-based Laboratory Management System developed by students of the Nuclear Engineering Department at Shaggar Institute of Technology (SIT).

**GitHub Repository:** https://github.com/muhammedamuhabie-crypto/NucG4-Laboratory-Management-System

## 1. Project Overview

NucG4 is a desktop application designed to support the management of nuclear engineering laboratory equipment and related laboratory activities.

The system provides tools for managing equipment inventory, borrowers, borrowing transactions, maintenance activities, fault reports, staff accounts, and laboratory safety records.

## 2. Main Features

- Equipment inventory management
- Borrower registration and management
- Equipment borrowing and return tracking
- Equipment maintenance records
- Equipment fault reporting
- Emergency incident reporting
- Unrepairable equipment declaration
- Staff account management
- Role-based access for Directors and Faculty
- Password recovery through email verification
- Persistent local data storage

## 3. Technologies Used

- Java 17
- Java Swing
- Apache Maven
- Jakarta Mail 2.0.1
- Object-Oriented Programming
- Git and GitHub

## 4. System Requirements

- JDK 17 or later
- Apache Maven 3.9 or later
- Windows, Linux, or macOS
- Internet connection for email-based password recovery

## 5. Project Structure

```text
NucG4-Laboratory-Management-System/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/sit/labinventory/
│       │       ├── App.java
│       │       ├── model/
│       │       ├── service/
│       │       └── ui/
│       └── resources/
├── docs/
├── data/
├── pom.xml
├── .gitignore
└── README.md
```

## 6. Installation and Launch

Clone the repository:

```bash
git clone https://github.com/muhammedamuhabie-crypto/NucG4-Laboratory-Management-System.git
```

Open the project directory:

```bash
cd NucG4-Laboratory-Management-System
```

Build the application:

```bash
mvn clean package
```

Launch the application:

```bash
mvn exec:java
```

## 7. Account Registration and Login

### First-Time Director Registration

1. Launch the application.
2. When no staff account exists, the initial Director setup screen is available.
3. Enter the required Director information.
4. Create and confirm a password.
5. Submit the registration form.
6. Sign in using the newly created Director account.

### Faculty Account Registration

1. Sign in using the Director account.
2. Open the Faculty Management section.
3. Enter the Faculty member's full name, date of birth, email address, username, and password.
4. Confirm the password.
5. Select Register Faculty.
6. The Faculty member can now sign in using the registered account.

Faculty Management is available only to Directors.

### Login and Password Recovery

Registered Directors and Faculty members can sign in using their usernames and passwords.

Password recovery is available through email verification.

## 8. Application Modules

| Module | Description |
|---|---|
| Dashboard | Displays laboratory management information and summaries. |
| Equipment | Manages equipment inventory and equipment conditions. |
| Maintenance | Records equipment maintenance activities. |
| Fault Reports | Records reported equipment faults. |
| Borrowers | Manages borrower information. |
| Borrowing | Handles equipment issuance and returns. |
| Emergency Reporting | Records incidents, severity, immediate actions, and report status. |
| Unrepairable Equipment | Records equipment declared unrepairable and the reasons for declaration. |
| Faculty Management | Allows Directors to register Faculty accounts. |

## 9. Data Storage

The application stores its records locally in the `data` directory.

Stored records include equipment, maintenance records, fault reports, staff accounts, borrowers, borrowing transactions, and safety records.

Runtime data files are excluded from Git to protect local application records.

Do not delete the `data` directory when updating the application if existing records must be preserved.

## 10. Development Team

| Team Member | Responsibility |
|---|---|
| Muhammed A. Muhabie | Main Project and Application Integration; Inventory and Borrower Management |
| Lamessa T. Halake | Equipment and Borrowing Management |
| Yonas A. Aseme | Borrowing Records and Transaction Support |
| Abdisa | Maintenance Management |
| Abdulmenan M. Abadilbi | Staff Management |

## 11. Academic Project Purpose

NucG4 is an academic software development project intended to organize nuclear engineering laboratory equipment, inventory, maintenance, borrowing, and safety-related records.

The application is a record-management system. It does not independently measure radiation, monitor physical laboratory conditions, or certify equipment safety.