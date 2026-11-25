package com.campus.service;

import com.campus.domain.*;
import com.campus.pattern.LimitedDurationBookingStrategy;
import com.campus.repository.memory.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests core use cases independently of MongoDB, using the same repository interfaces. */
class ReservationWorkflowTest {
    private InMemoryStudentRepository students;
    private InMemoryStudyRoomRepository rooms;
    private InMemoryReservationRepository reservations;
    private ReservationService booking;
    private RoomManagementService management;
    private CampusAdministrator admin;
    private final LocalDateTime start = LocalDateTime.of(2026, 12, 10, 10, 0);
    private final LocalDateTime end = LocalDateTime.of(2026, 12, 10, 12, 0);

    @BeforeEach
    void setup() {
        students = new InMemoryStudentRepository();
        rooms = new InMemoryStudyRoomRepository();
        reservations = new InMemoryReservationRepository();
        students.save(new Student("S001", "Student One"));
        students.save(new Student("S002", "Student Two"));
        rooms.save(new StudyRoom("R101", "Library Level 1", 4, List.of("Whiteboard")));
        admin = new CampusAdministrator("A001", "Admin One");
        booking = new ReservationService(students, rooms, reservations);
        management = new RoomManagementService(rooms, reservations);
    }

    @Test
    void validBookingIsConfirmedAndSaved() {
        Reservation created = booking.makeReservation("S001", "R101", start, end);
        assertEquals(ReservationStatus.CONFIRMED, created.getStatus());
        assertEquals(created.getReservationId(), reservations.findById(created.getReservationId()).orElseThrow().getReservationId());
        assertEquals(1, booking.viewMyReservations("S001").size());
    }

    @Test
    void overlappingBookingIsRejected() {
        booking.makeReservation("S001", "R101", start, end);
        assertThrows(IllegalStateException.class, () -> booking.makeReservation("S002", "R101", start.plusHours(1), end.plusHours(1)));
        assertEquals(0, booking.viewMyReservations("S002").size());
    }

    @Test
    void touchingIntervalsAreAllowed() {
        booking.makeReservation("S001", "R101", start, end);
        assertDoesNotThrow(() -> booking.makeReservation("S002", "R101", end, end.plusHours(1)));
    }

    @Test
    void invalidTimeRangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> booking.makeReservation("S001", "R101", end, start));
        assertThrows(IllegalArgumentException.class, () -> booking.makeReservation("S001", "R101", start, start));
    }

    @Test
    void onlyOwnerCanCancelAndCancelledSlotCanBeRebooked() {
        Reservation r = booking.makeReservation("S001", "R101", start, end);
        assertThrows(IllegalStateException.class, () -> booking.cancelReservation("S002", r.getReservationId()));
        assertEquals(ReservationStatus.CONFIRMED, r.getStatus());
        booking.cancelReservation("S001", r.getReservationId());
        assertEquals(ReservationStatus.CANCELLED, r.getStatus());
        assertThrows(IllegalStateException.class, () -> booking.cancelReservation("S001", r.getReservationId()));
        assertDoesNotThrow(() -> booking.makeReservation("S002", "R101", start, end));
    }

    @Test
    void maintenanceBlocksBooking() {
        management.addMaintenance(admin, "R101", start, end, "Cleaning");
        assertThrows(IllegalStateException.class, () -> booking.makeReservation("S001", "R101", start.plusMinutes(30), end));
        assertTrue(booking.searchAvailableRooms(start, end, 2).isEmpty());
    }

    @Test
    void maintenanceCannotDisruptExistingConfirmedBooking() {
        booking.makeReservation("S001", "R101", start, end);
        assertThrows(IllegalStateException.class, () -> management.addMaintenance(admin, "R101", start, end, "Cleaning"));
    }

    @Test
    void strategyEnforcesMaximumDuration() {
        ReservationService limited = new ReservationService(students, rooms, reservations,
            new LimitedDurationBookingStrategy(Duration.ofHours(2)));
        assertThrows(IllegalArgumentException.class, () -> limited.makeReservation("S001", "R101", start, start.plusHours(3)));
        assertDoesNotThrow(() -> limited.makeReservation("S001", "R101", start, end));
    }

    @Test
    void roomCapacitySearchAndUpdatesWork() {
        assertEquals(1, booking.searchAvailableRooms(start, end, 4).size());
        assertTrue(booking.searchAvailableRooms(start, end, 5).isEmpty());
        management.updateRoom(admin, "R101", "Quiet Zone", 8, List.of("Quiet"));
        assertEquals(1, booking.searchAvailableRooms(start, end, 8).size());
        assertEquals("Quiet Zone", rooms.findById("R101").orElseThrow().getLocation());
    }
}
