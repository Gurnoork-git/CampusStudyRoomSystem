package com.campus;

import com.campus.domain.Student;
import com.campus.domain.StudyRoom;
import com.campus.persistence.mongodb.MongoReservationRepository;
import com.campus.persistence.mongodb.MongoStudentRepository;
import com.campus.persistence.mongodb.MongoStudyRoomRepository;
import com.campus.presentation.ConsoleMenu;
import com.campus.service.ReservationService;
import com.campus.service.RoomManagementService;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import java.util.List;
import java.util.Scanner;

/** MongoDB-backed application entry point; shares the same service/repository interfaces. */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || !(uri.startsWith("mongodb+srv://") || uri.startsWith("mongodb://"))) {
            System.err.println("MONGODB_URI is missing or invalid. Configure it in this terminal first.");
            return;
        }
        try (MongoClient client = MongoClients.create(uri)) {
            MongoDatabase database = client.getDatabase("campus_room_reservation");
            database.runCommand(new Document("ping", 1));
            System.out.println("MongoDB connected to campus_room_reservation.");

            var students = new MongoStudentRepository(database);
            var rooms = new MongoStudyRoomRepository(database);
            var reservations = new MongoReservationRepository(database);

            // Safe demo seeding: preserve existing records on every restart.
            if (students.findById("S001").isEmpty()) students.save(new Student("S001", "Demo Student One"));
            if (students.findById("S002").isEmpty()) students.save(new Student("S002", "Demo Student Two"));
            if (rooms.findById("R101").isEmpty()) rooms.save(new StudyRoom("R101", "Library Level 1", 4, List.of("Whiteboard")));
            if (rooms.findById("R202").isEmpty()) rooms.save(new StudyRoom("R202", "Learning Centre Level 2", 8, List.of("Projector", "Whiteboard")));
            if (rooms.findById("R303").isEmpty()) rooms.save(new StudyRoom("R303", "Library Level 3", 2, List.of("Quiet")));

            var bookingService = new ReservationService(students, rooms, reservations);
            var roomService = new RoomManagementService(rooms, reservations);
            new ConsoleMenu(new Scanner(System.in), students, rooms, bookingService, roomService).run();
        } catch (Exception ex) {
            System.err.println("MongoDB startup failed: " + ex.getClass().getSimpleName()
                    + " - " + ex.getMessage());
            System.err.println("Check network access, Database Access user/password, and the URI.");
        }
    }
}
