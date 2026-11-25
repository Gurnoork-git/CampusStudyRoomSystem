# COMP 371 — Campus Study Room Reservation System

Java 21 + Maven + MongoDB Atlas. Includes all project source, design pattern classes, and JUnit tests.

## Requirements
- JDK 21
- Maven 3.9+ (3.10.2 works)
- MongoDB Atlas database account and network access

## Running
Open a PowerShell terminal in the `CampusStudyRoomSystem` directory.

Configure your **private** MongoDB URI in the same terminal (never commit or paste it into the project):

```powershell
$secureUri = Read-Host "Paste MongoDB URI" -AsSecureString
$env:MONGODB_URI = [System.Net.NetworkCredential]::new("", $secureUri).Password.Trim()
```

Then run:

```powershell
mvn clean test
mvn compile exec:java
```

If `mvn` is not in your PATH, call your local `mvn.cmd` using its full path, as you did previously.

Database: `campus_room_reservation`, collections: `rooms`, `students`, `reservations`.

## Packages
- `domain`: Student, StudyRoom, Reservation, CampusAdministrator, UnavailabilityPeriod, ReservationStatus
- `repository`: domain-oriented repository interfaces and in-memory adapters
- `persistence.mongodb`: MongoDB implementations of the repositories
- `service`: reservation / room management use cases
- `pattern`: Strategy and State pattern implementations
- `presentation`: interactive console
- `src/test`: JUnit 5 test suite

The demo console has no real university SSO; it uses predefined student IDs and a demonstration administrator mode. Do not represent it as production authentication.

## Security
Don't commit real MongoDB credentials or full connection URLs. Rotate any credentials accidentally posted or exposed.

## Verification
Run `mvn clean test` locally and capture the actual test summary. Verify persisted reservations from Atlas and across application restarts. This bundle's structure was assembled from the prior shared packages, but it does not by itself prove that every test passes on your laptop.
