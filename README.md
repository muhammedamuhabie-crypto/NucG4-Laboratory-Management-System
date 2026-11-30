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
- Local storage of application records

## Technology

- Java 17+
- Java Swing
- Object-Oriented Programming
- Git and GitHub

## Project Structure

    NucG4-Laboratory-Management-System/
    ├── src/
    │   └── main/
    │       └── java/
    │           └── com/sit/labinventory/
    │               ├── App.java
    │               ├── model/
    │               ├── service/
    │               └── ui/
    ├── docs/
    ├── nucg4-icon.png
    ├── nucg4-logo.png
    ├── pom.xml
    └── README.md

## Requirements

- JDK 17 or later
- Windows, Linux, or macOS

## Compile and Run

Compile the Java source files:

    New-Item -ItemType Directory -Force .\target\manual-classes | Out-Null
    $sources = Get-ChildItem .\src\main\java -Recurse -Filter *.java
    javac --release 17 -encoding UTF-8 -d .\target\manual-classes $sources.FullName

Run the application:

    java -cp .\target\manual-classes com.sit.labinventory.App

## Data Storage

The application stores its local records in the data directory. Runtime data files are excluded from Git to avoid publishing local application records.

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
