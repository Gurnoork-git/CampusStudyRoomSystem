# COMP 371 – Campus Study Room Reservation System

**Team Members:** Harshun Bhardwaj and Gurnoor Kaur  
**Course:** COMP 371  
**Project:** Campus Study Room Reservation System

## 1. Project Overview

The Campus Study Room Reservation System is a Java-based console application that allows students to search for available study rooms, create reservations, cancel bookings, and view reservation history.

The system also provides administrator functionality for managing study rooms and scheduling maintenance periods.

The application uses Java 21, Apache Maven, MongoDB Atlas, and JUnit 5. Its object-oriented design incorporates the Repository, Strategy, and State design patterns.

## 2. System Features

### Student Features
- Search for available study rooms.
- Create room reservations.
- Prevent overlapping reservations.
- Cancel existing reservations.
- View reservation history.

### Administrator Features
- Add new study rooms.
- View existing study rooms.
- Update room information.
- Schedule room maintenance periods.
- Prevent reservations during scheduled maintenance.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application implementation |
| Apache Maven | Project build and dependency management |
| MongoDB Atlas | Database persistence |
| JUnit 5 | Automated unit testing |
| GitHub | Version control and team collaboration |
| UML | System modelling and design documentation |

## 4. System Requirements

Before running the application, ensure the following are available:

- Java Development Kit (JDK) 21
- Apache Maven 3.9 or later
- MongoDB Atlas access
- Internet connection for MongoDB Atlas
- PowerShell or another compatible terminal

## 5. Running the Application

### Step 1: Open the Project Directory

Extract the submitted ZIP file.

Open a PowerShell terminal in the extracted project root directory containing `pom.xml` and `src/`.

### Step 2: Configure MongoDB Atlas

Set the MongoDB connection URI as an environment variable.

In PowerShell:

```powershell
$secureUri = Read-Host "Paste MongoDB URI" -AsSecureString
$env:MONGODB_URI = [System.Net.NetworkCredential]::new("", $secureUri).Password.Trim()
```

Use a valid MongoDB Atlas connection URI with appropriate database and network permissions.

Do not store database passwords directly in the source code.

**Database:** `campus_room_reservation`

**Collections:**
- `rooms`
- `students`
- `reservations`

### Step 3: Build and Test

Run the following command:

```powershell
mvn clean test
```

This command compiles the application and executes the JUnit test suite.

### Step 4: Launch the Application

Run:

```powershell
mvn compile exec:java
```

If the Maven configuration does not specify the main class, use:

```powershell
mvn compile exec:java "-Dexec.mainClass=com.campus.Main"
```

The main class must match the package declaration in the project source.

If Maven is not available through the system PATH, use the full path to the local `mvn.cmd` executable.

## 6. Project Structure

```text
COMP371_Project/
├── README.md
├── documentation.pdf
├── contribution-declaration.pdf
├── COMP371_Final_Project_Report.docx
├── pom.xml
├── .gitignore
├── src/
│   ├── main/
│   │   └── java/
│   └── test/
│       └── java/
└── supporting_materials/
    ├── COMP371_Presentation_Slides.pptx
    ├── UML_Diagrams/
    │   ├── 00_Conceptual_Domain_Model.png
    │   ├── 01_Architecture_Package_Diagram.png
    │   ├── 02_Design_Class_Diagram.png
    │   ├── 03_Make_Reservation_Sequence.png
    │   ├── 04_Cancel_Reservation_Sequence.png
    │   ├── 05_Reservation_Activity.png
    │   ├── 06_Reservation_State.png
    │   └── UML_Diagrams_Readable.pdf
    └── Verification_Evidence/
        ├── EVIDENCE_INDEX.md
        └── 24 numbered screenshots
```

## 7. Application Architecture

The project follows an object-oriented architecture with the following components:

- **Domain:** Student, StudyRoom, Reservation, CampusAdministrator, UnavailabilityPeriod, and ReservationStatus.
- **Repository:** Repository interfaces and in-memory implementations.
- **Persistence:** MongoDB implementations responsible for storing and retrieving application data.
- **Service:** Reservation and room-management business logic.
- **Pattern:** Strategy and State design pattern implementations.
- **Presentation:** Console-based user interface.
- **Testing:** JUnit 5 tests for application business rules.

## 8. UML Documentation

The final UML diagrams are located in:

`supporting_materials/UML_Diagrams/`

Seven UML diagrams are provided:

1. Conceptual Domain Model
2. Architecture and Package Diagram
3. Design Class Diagram
4. Make Reservation Sequence Diagram
5. Cancel Reservation Sequence Diagram
6. Reservation Activity Diagram
7. Reservation State Diagram

A consolidated PDF, `UML_Diagrams_Readable.pdf`, is included in the same directory for convenient viewing.

The diagrams illustrate the system's domain relationships, architectural boundaries, object interactions, reservation workflows, and state transitions.

## 9. Testing and Verification

The project was tested using Java 21 and Apache Maven on the team's Windows development environment.

Previous verification runs demonstrated:

- Successful Maven compilation and build.
- Nine passing JUnit tests.
- Successful MongoDB Atlas connection.
- Room availability searches.
- Successful reservations and overlapping-booking rejection.
- Reservation cancellation and history retrieval.
- Administrator room-management functionality.
- Maintenance conflict handling.
- Database persistence across application restarts.

These results are supported by screenshots from the development and testing sessions. They should be reproduced in the evaluator's environment using appropriate MongoDB Atlas access.

### Verification Evidence

The `supporting_materials/Verification_Evidence/` folder contains **24 numbered screenshots**.

Evidence categories include:

| Screenshot numbers | Verification area |
|---|---|
| 01–03, 24 | Maven compilation and builds |
| 04–11 | Student reservation workflows |
| 12–16 | Administrator and maintenance functionality |
| 17–19, 21–23 | MongoDB Atlas integration and persistence |
| 20, 24 | JUnit testing |

The complete screenshot catalogue is available in:

`supporting_materials/Verification_Evidence/EVIDENCE_INDEX.md`

Screenshots provide supporting evidence and do not replace executing the application and its tests.

## 10. Project Documentation

The project includes:

- **`documentation.pdf`:** Final project documentation, including requirements, UML diagrams, architecture, implementation decisions, testing, and design-to-code traceability.
- **`COMP371_Final_Project_Report.docx`:** Editable Word version of the report.
- **`contribution-declaration.pdf`:** Combined document containing both team members' individual contribution declarations.
- **`supporting_materials/`:** Presentation slides, final UML diagrams, and verification screenshots.

## 11. Team Contributions

### Harshun Bhardwaj

- Implemented the Java application and business logic.
- Developed reservation and room-management services.
- Integrated MongoDB Atlas persistence.
- Implemented and executed JUnit tests.
- Completed the final project report and documentation.
- Reviewed and refined UML diagrams.
- Finalized the presentation slides.

### Gurnoor Kaur

- Created the initial UML diagrams.
- Set up and organized the GitHub repository.
- Supported project version control and collaboration.
- Started the presentation slides.

The individual contributions are documented in `contribution-declaration.pdf`.

## 12. GitHub Repository

Project repository:

https://github.com/GurnoorK-git/CampusStudyRoomSystem

The repository provides project version-control history and collaboration records.

## 13. Security and Limitations

- MongoDB credentials are configured using the `MONGODB_URI` environment variable.
- Database passwords and complete connection URIs should not be committed to GitHub.
- The application uses predefined student identifiers and a demonstration administrator mode.
- The console application does not implement production university single sign-on or enterprise-grade authentication.
- MongoDB Atlas access must be configured separately for each environment.

## 14. Conclusion

The Campus Study Room Reservation System demonstrates object-oriented analysis, UML modelling, design pattern implementation, Java application development, MongoDB persistence, and automated testing.

The submitted source code, documentation, UML diagrams, and verification evidence collectively demonstrate the implemented system and its core functionality.
