package com.campus.presentation;

import com.campus.domain.CampusAdministrator;
import com.campus.domain.Reservation;
import com.campus.domain.Student;
import com.campus.domain.StudyRoom;
import com.campus.repository.StudentRepository;
import com.campus.repository.StudyRoomRepository;
import com.campus.service.ReservationService;
import com.campus.service.RoomManagementService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/** Console-only UI. Domain rules remain in services and domain entities. */
public final class ConsoleMenu {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Scanner input;
    private final StudentRepository students;
    private final StudyRoomRepository rooms;
    private final ReservationService reservations;
    private final RoomManagementService roomManagement;

    public ConsoleMenu(Scanner input, StudentRepository students, StudyRoomRepository rooms,
                       ReservationService reservations, RoomManagementService roomManagement) {
        this.input = input;
        this.students = students;
        this.rooms = rooms;
        this.reservations = reservations;
        this.roomManagement = roomManagement;
    }

    public void run() {
        while (true) {
            System.out.println("\n=== CAMPUS STUDY ROOM RESERVATION SYSTEM ===");
            System.out.println("1. Student menu");
            System.out.println("2. Administrator menu (demo mode)");
            System.out.println("0. Exit");
            switch (read("Choice: ")) {
                case "1" -> studentMenu();
                case "2" -> administratorMenu();
                case "0" -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void studentMenu() {
        String studentId = read("Enter student ID (demo: S001 or S002): ");
        Student student = students.findById(studentId).orElse(null);
        if (student == null) { System.out.println("Student not found. Use S001 or S002 in demo mode."); return; }
        while (true) {
            System.out.println("\n--- STUDENT: " + student.getName() + " ---");
            System.out.println("1. Search available rooms");
            System.out.println("2. Make a reservation");
            System.out.println("3. Cancel my reservation");
            System.out.println("4. View my reservations");
            System.out.println("0. Back");
            String choice = read("Choice: ");
            if (choice.equals("0")) return;
            try {
                switch (choice) {
                    case "1" -> searchRooms();
                    case "2" -> makeReservation(studentId);
                    case "3" -> cancelReservation(studentId);
                    case "4" -> viewReservations(studentId);
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Request rejected: " + ex.getMessage());
            }
        }
    }

    private void searchRooms() {
        LocalDateTime start = readDateTime("Start (yyyy-MM-dd HH:mm): ");
        LocalDateTime end = readDateTime("End   (yyyy-MM-dd HH:mm): ");
        int capacity = readPositiveInt("Required capacity: ");
        List<StudyRoom> available = reservations.searchAvailableRooms(start, end, capacity);
        if (available.isEmpty()) System.out.println("No available rooms match your request.");
        else {
            System.out.println("Available rooms:");
            available.forEach(this::displayRoom);
        }
    }

    private void makeReservation(String studentId) {
        System.out.println("Rooms (availability is checked when booking):");
        rooms.findAll().forEach(this::displayRoom);
        String roomId = read("Room ID: ");
        LocalDateTime start = readDateTime("Start (yyyy-MM-dd HH:mm): ");
        LocalDateTime end = readDateTime("End   (yyyy-MM-dd HH:mm): ");
        Reservation booking = reservations.makeReservation(studentId, roomId, start, end);
        System.out.println("RESERVATION CONFIRMED. ID: " + booking.getReservationId());
        displayReservation(booking);
    }

    private void cancelReservation(String studentId) {
        viewReservations(studentId);
        String reservationId = read("Reservation ID to cancel: ");
        Reservation cancelled = reservations.cancelReservation(studentId, reservationId);
        System.out.println("Reservation cancelled: " + cancelled.getReservationId());
    }

    private void viewReservations(String studentId) {
        List<Reservation> found = reservations.viewMyReservations(studentId);
        if (found.isEmpty()) System.out.println("No reservations found.");
        else found.forEach(this::displayReservation);
    }

    private void administratorMenu() {
        // Demonstration-only role switch; no real authentication is implemented.
        CampusAdministrator admin = new CampusAdministrator("A001", "Campus Demo Admin");
        while (true) {
            System.out.println("\n--- ADMINISTRATOR MENU (DEMO MODE) ---");
            System.out.println("1. View all rooms");
            System.out.println("2. Add a room");
            System.out.println("3. Update room details");
            System.out.println("4. Mark room unavailable for maintenance");
            System.out.println("0. Back");
            String choice = read("Choice: ");
            if (choice.equals("0")) return;
            try {
                switch (choice) {
                    case "1" -> rooms.findAll().forEach(this::displayRoom);
                    case "2" -> addRoom(admin);
                    case "3" -> updateRoom(admin);
                    case "4" -> addMaintenance(admin);
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Request rejected: " + ex.getMessage());
            }
        }
    }

    private void addRoom(CampusAdministrator admin) {
        StudyRoom room = roomManagement.addRoom(admin, read("New room ID: "),
                read("Location: "), readPositiveInt("Capacity: "), readFeatures());
        System.out.println("Room added: " + room.getRoomId());
    }

    private void updateRoom(CampusAdministrator admin) {
        StudyRoom room = roomManagement.updateRoom(admin, read("Room ID: "),
                read("Updated location: "), readPositiveInt("Updated capacity: "), readFeatures());
        System.out.println("Room updated: " + room.getRoomId());
    }

    private void addMaintenance(CampusAdministrator admin) {
        String roomId = read("Room ID: ");
        LocalDateTime start = readDateTime("Maintenance start (yyyy-MM-dd HH:mm): ");
        LocalDateTime end = readDateTime("Maintenance end   (yyyy-MM-dd HH:mm): ");
        String reason = read("Reason: ");
        roomManagement.addMaintenance(admin, roomId, start, end, reason);
        System.out.println("Maintenance scheduled for room " + roomId);
    }

    private List<String> readFeatures() {
        String raw = read("Features (comma-separated, e.g. Projector, Whiteboard): ");
        if (raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private int readPositiveInt(String prompt) {
        String text = read(prompt);
        try {
            int value = Integer.parseInt(text);
            if (value < 1) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a positive whole number");
        }
    }

    private LocalDateTime readDateTime(String prompt) {
        String text = read(prompt);
        try { return LocalDateTime.parse(text, DATE_TIME); }
        catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Use date/time format yyyy-MM-dd HH:mm");
        }
    }

    private String read(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            System.out.println("\nInput ended. Exiting.");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    private void displayRoom(StudyRoom room) {
        System.out.printf("  %s | %s | Capacity: %d | Features: %s | Maintenance periods: %d%n",
                room.getRoomId(), room.getLocation(), room.getCapacity(),
                room.getFeatures(), room.getUnavailabilityPeriods().size());
    }

    private void displayReservation(Reservation reservation) {
        System.out.printf("  ID: %s | Room: %s | %s to %s | Status: %s%n",
                reservation.getReservationId(), reservation.getRoomId(),
                reservation.getStartDateTime().format(DATE_TIME),
                reservation.getEndDateTime().format(DATE_TIME), reservation.getStatus());
    }
}
