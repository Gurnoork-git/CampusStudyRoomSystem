# COMP 371 – Campus Study Room Reservation System

**Course:** COMP 371  
**Project:** Campus Study Room Reservation System  
**Team Members:** Harshun Bhardwaj and Gurnoor Kaur  
**Technologies:** Java 21, Maven, MongoDB Atlas, JUnit 5

## 1. Project Overview

The Campus Study Room Reservation System is a Java-based console application designed to manage campus study room bookings.

Students can search for available rooms, make reservations, cancel bookings, and view reservation history. Administrators can manage study rooms and schedule maintenance periods.

The application follows object-oriented design principles and implements the Repository, Strategy, and State design patterns.

## 2. System Features

### Student Features

- Search for available study rooms based on capacity and time.
- Create study room reservations.
- Prevent overlapping reservations.
- Cancel existing reservations.
- View current and previous reservations.
- Rebook rooms after cancellation when available.

### Administrator Features

- Add new study rooms.
- View existing rooms.
- Update room information.
- Schedule room maintenance periods.
- Prevent maintenance scheduling conflicts with confirmed reservations.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| Apache Maven | Build and dependency management |
| MongoDB Atlas | Database persistence |
| JUnit 5 | Automated unit testing |
| GitHub | Version control and team collaboration |
| UML | Object-oriented analysis and design |

## 4. Requirements

To run the application, the following are required:

- Java Development Kit (JDK) 21
- Apache Maven 3.9 or later
- MongoDB Atlas database access
- Internet connection for MongoDB Atlas
- PowerShell or a compatible terminal

## 5. Running the Application

### Step 1: Open the Project Directory

Clone or download the repository.

Open a terminal in the project root directory containing `pom.xml` and `src/`.

### Step 2: Configure MongoDB Atlas

Set the MongoDB connection string using the `MONGODB_URI` environment variable.

In PowerShell:

```powershell
$secureUri = Read-Host "Paste MongoDB Atlas URI" -AsSecureString
$env:MONGODB_URI = [System.Net.NetworkCredential]::new("", $secureUri).Password.Trim()
```

Use a valid MongoDB Atlas URI and ensure the database user has the required permissions.

**Database:** `campus_room_reservation`

**Collections:**
- `rooms`
- `students`
- `reservations`

Do not commit database credentials or complete connection strings containing passwords to GitHub.

### Step 3: Build and Test

```powershell
mvn clean test
```

This command compiles the Java application and executes the JUnit tests.

### Step 4: Launch the Application

```powershell
mvn compile exec:java "-Dexec.mainClass=com.campus.Main"
```

The application connects to MongoDB Atlas and launches the console interface when valid database credentials and network access are available.

## 6. Project Structure

```text
CampusStudyRoomSystem/
├── README.md
├── PROJECT_UPDATES_AND_CONTRIBUTIONS.md
├── pom.xml
├── .gitignore
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── campus/
    │               ├── Main.java
    │               ├── domain/
    │               ├── pattern/
    │               ├── persistence/
    │               │   └── mongodb/
    │               ├── presentation/
    │               ├── repository/
    │               └── service/
    └── test/
        └── java/
            └── com/
                └── campus/
                    └── service/
                        └── ReservationWorkflowTest.java
```

The final submission ZIP additionally contains the project report, contribution declarations, UML diagrams, presentation slides, and verification evidence.

## 7. Application Architecture

The application is organized into the following components:

- **Domain:** Core business entities, including Student, StudyRoom, Reservation, CampusAdministrator, and UnavailabilityPeriod.
- **Repository:** Interfaces and in-memory implementations for accessing domain data.
- **Persistence:** MongoDB repository implementations.
- **Service:** Business logic for reservations and room management.
- **Pattern:** Strategy and State design pattern implementations.
- **Presentation:** Console-based user interface.
- **Testing:** JUnit 5 tests covering reservation workflows and business rules.

## 8. Design Patterns

### Repository Pattern

Separates business logic from data storage and allows the application to use repository interfaces with different implementations.

### Strategy Pattern

Supports interchangeable booking-validation strategies, including standard booking and limited-duration validation.

### State Pattern

Manages reservation lifecycle transitions, including confirmed and cancelled reservations.

## 9. Testing and Verification

The project was tested using Java 21 and Apache Maven on the team's Windows development environment.

The recorded Maven test execution produced:

- **Tests run:** 9
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0
- **Build result:** BUILD SUCCESS

Additional testing sessions demonstrated:

- Room availability searches.
- Successful reservation creation.
- Rejection of overlapping reservations.
- Reservation cancellation and history retrieval.
- Administrator room-management functionality.
- Maintenance conflict handling.
- MongoDB Atlas connectivity.
- Database persistence across application restarts.

The final submission includes 24 numbered verification screenshots under:

`supporting_materials/Verification_Evidence/`

These screenshots document previous testing sessions and supplement the runnable source code.

## 10. UML and Project Documentation

The final submission includes seven UML diagrams:

1. Conceptual Domain Model
2. Architecture and Package Diagram
3. Design Class Diagram
4. Make Reservation Sequence Diagram
5. Cancel Reservation Sequence Diagram
6. Reservation Activity Diagram
7. Reservation State Diagram

These diagrams are available in the submitted ZIP under:

`supporting_materials/UML_Diagrams/`

The complete project report is provided as `documentation.pdf`.

## 11. Team Contributions

### Harshun Bhardwaj

- Developed the Java application, including the domain classes and console interface.
- Implemented reservation and room-management services.
- Implemented Repository, Strategy, and State design patterns.
- Integrated MongoDB Atlas persistence.
- Developed and executed JUnit tests.
- Completed the final report and technical documentation.
- Reviewed and refined the UML diagrams.
- Finalized the project presentation slides.
- Organized verification evidence and final submission materials.
- Updated the GitHub README and project documentation.

### Gurnoor Kaur

- Created the initial UML diagrams.
- Set up and organized the GitHub repository.
- Uploaded the initial project files.
- Started the presentation slides.

### GitHub Contribution Clarification

The initial repository commit was made using Gurnoor Kaur's GitHub account because she managed the repository setup and initial file upload.

The Java application and its implementation were developed by Harshun Bhardwaj.

GitHub commit authorship reflects repository activity and does not necessarily indicate who originally developed each source file.

Both students' responsibilities are documented in the combined `contribution-declaration.pdf` included in the final submission.

Additional details are available in `PROJECT_UPDATES_AND_CONTRIBUTIONS.md`.

## 12. GitHub Repository

**Repository:** [Campus Study Room Reservation System](https://github.com/Gurnoork-git/CampusStudyRoomSystem)

**Repository URL:**  
https://github.com/Gurnoork-git/CampusStudyRoomSystem

**Branch:** `main`

## 13. Security and Limitations

- MongoDB credentials are configured through the `MONGODB_URI` environment variable.
- Passwords and complete connection strings containing credentials must not be committed to the repository.
- The application uses predefined student identifiers for demonstration purposes.
- Administrator access is demonstration-based and does not provide production-grade authentication.
- MongoDB Atlas access must be configured separately in each execution environment.

## 14. Conclusion

The Campus Study Room Reservation System demonstrates object-oriented analysis and design, Java application development, UML modelling, design pattern implementation, MongoDB database integration, and automated testing.

The project source code, final report, UML diagrams, contribution declarations, and verification screenshots provide supporting documentation for the implemented system.
