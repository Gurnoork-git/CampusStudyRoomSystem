package com.campus.service;

import com.campus.domain.Reservation;
import com.campus.domain.Student;
import com.campus.domain.StudyRoom;
import com.campus.repository.ReservationRepository;
import com.campus.repository.StudentRepository;
import com.campus.repository.StudyRoomRepository;
import java.time.LocalDateTime;
import com.campus.pattern.BookingValidationStrategy;
import com.campus.pattern.StandardBookingStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Coordinates F1-F5. Business rules are separate from storage adapters. */
public final class ReservationService {
    private final StudentRepository students;
    private final StudyRoomRepository rooms;
    private final ReservationRepository reservations;
    private final BookingValidationStrategy bookingStrategy;

    public ReservationService(StudentRepository students, StudyRoomRepository rooms,
                              ReservationRepository reservations) {
        this(students, rooms, reservations, new StandardBookingStrategy());
    }

    /** Strategy can be changed without changing repository or presentation logic. */
    public ReservationService(StudentRepository students, StudyRoomRepository rooms,
                              ReservationRepository reservations,
                              BookingValidationStrategy bookingStrategy) {
        this.students = Objects.requireNonNull(students, "students");
        this.rooms = Objects.requireNonNull(rooms, "rooms");
        this.reservations = Objects.requireNonNull(reservations, "reservations");
        this.bookingStrategy = Objects.requireNonNull(bookingStrategy, "bookingStrategy");
    }

    public List<StudyRoom> searchAvailableRooms(LocalDateTime start, LocalDateTime end, int capacity) {
        bookingStrategy.validate(start, end);
        if (capacity <= 0) throw new IllegalArgumentException("Required capacity must be positive");
        List<StudyRoom> available = new ArrayList<>();
        for (StudyRoom room : rooms.findAll()) {
            if (room.getCapacity() >= capacity && isRoomAvailable(room, start, end)) available.add(room);
        }
        return available;
    }

    public Reservation makeReservation(String studentId, String roomId,
                                       LocalDateTime start, LocalDateTime end) {
        bookingStrategy.validate(start, end);
        requireStudent(studentId);
        StudyRoom room = requireRoom(roomId);
        if (!isRoomAvailable(room, start, end)) {
            throw new IllegalStateException("Room is unavailable for the requested time");
        }
        Reservation reservation = new Reservation(UUID.randomUUID().toString(), studentId, roomId, start, end);
        reservations.save(reservation);
        return reservation;
    }

    public Reservation cancelReservation(String studentId, String reservationId) {
        requireStudent(studentId);
        Reservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));
        // Domain validates ownership and prevents repeat cancellations.
        reservation.cancel(studentId);
        reservations.save(reservation);
        return reservation;
    }

    public List<Reservation> viewMyReservations(String studentId) {
        requireStudent(studentId);
        return reservations.findByStudent(studentId);
    }

    public boolean isRoomAvailable(StudyRoom room, LocalDateTime start, LocalDateTime end) {
        validateInterval(start, end);
        return !room.isUnavailableDuring(start, end)
                && reservations.findActiveOverlapping(room.getRoomId(), start, end).isEmpty();
    }

    private Student requireStudent(String studentId) {
        return students.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
    }
    private StudyRoom requireRoom(String roomId) {
        return rooms.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
    }
    static void validateInterval(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
    }
}
