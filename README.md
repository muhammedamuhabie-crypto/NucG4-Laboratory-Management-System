# NucG4 – Laboratory Management System

A Java Swing-based Laboratory Management System developed by students of the Nuclear Engineering Department at Shaggar Institute of Technology (SIT).

## Project Overview

NucG4 is a desktop application designed to support the management of nuclear engineering laboratory equipment and related laboratory activities.

The system provides tools for organizing equipment records, managing borrowers, tracking equipment borrowing and returns, recording maintenance activities, and managing laboratory staff.

## Main Features

- Equipment inventory management
- Borrower registration and management
- Equipment borrowing and return records
- Equipment maintenance records
- Equipment fault reporting
- Staff management
- Role-based access for Directors and Faculty
- Password recovery through email verification
- Local storage of application records

## Technology and Dependencies

- Java 17 – Programming language
- Java Swing – Desktop graphical user interface
- Jakarta Mail 2.0.1 – Email delivery for password recovery
- Apache Maven – Dependency management and build automation
- Object-Oriented Programming
- Git and GitHub – Version control and collaboration

## Project Structure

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
    │           └── images/
    ├── docs/
    ├── data/
    ├── pom.xml
    ├── .gitignore
    └── README.md

## Requirements

- JDK 17 or later (required to run the application)
- Apache Maven 3.9 or later
- Windows, Linux, or macOS
- Internet connection for email-based password recovery

## Build and Run

Open a terminal in the project directory.

Build the project:

    mvn clean package

Run the standalone executable JAR:

    java -jar target/nuclear-lab-inventory-1.0.0.jar

Alternatively, run directly through Maven during development:

    mvn exec:java

The executable JAR includes the required application dependencies. Maven automatically downloads the dependencies specified in pom.xml when building the project.

## Data Storage

The application stores its local records in the data directory. Runtime data files are excluded from Git to avoid publishing local application records.

## Demo Accounts

Separate Director and Faculty demonstration credentials are provided in the DEMO_CREDENTIALS.txt file for academic evaluation.

These accounts are intended for demonstration purposes only.

## Development Team

| Team Member | Student ID | Responsibility |
|---|---|---|
| Lamessa T. Halake | SIT-ST-2029-00230 | Team Leader; Equipment and Borrowing Management |
| Muhammed A. Muhabie | SIT-ST-2029-00133 | Application Integration, Inventory and Borrower Management |
| Abdisa D. Jarso | SIT-ST-2029-00075 | Maintenance Management |
| Abdulmenan M. Abadilbi | SIT-ST-2029-00081 | Staff Management |
| Yonas A. Aseme | SIT-ST-2029-00062 | Borrowing Records and Transaction Support |

## Collaboration

Team members should work on their assigned tasks using their own GitHub accounts and branches. Changes should be reviewed and merged into main through pull requests.

Shared classes should be coordinated between the responsible team members before changes are made.

## Project Purpose

This project is an academic software development project for organizing laboratory equipment inventory and maintenance activities. It is a record-management application and does not itself measure radiation or certify equipment safety.
