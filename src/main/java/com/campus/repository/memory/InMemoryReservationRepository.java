package com.campus.repository.memory;

import com.campus.domain.Reservation;
import com.campus.repository.ReservationRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Temporary adapter; data disappears when the process exits. */
public final class InMemoryReservationRepository implements ReservationRepository {
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();

    @Override public Optional<Reservation> findById(String reservationId) {
        return Optional.ofNullable(reservations.get(reservationId));
    }
    @Override public List<Reservation> findByStudent(String studentId) {
        List<Reservation> results = new ArrayList<>();
        for (Reservation reservation : reservations.values()) {
            if (reservation.getStudentId().equals(studentId)) results.add(reservation);
        }
        return results;
    }
    @Override public List<Reservation> findActiveOverlapping(String roomId, LocalDateTime start, LocalDateTime end) {
        List<Reservation> results = new ArrayList<>();
        for (Reservation reservation : reservations.values()) {
            if (reservation.conflictsWith(roomId, start, end)) results.add(reservation);
        }
        return results;
    }
    @Override public void save(Reservation reservation) {
        Objects.requireNonNull(reservation, "reservation");
        reservations.put(reservation.getReservationId(), reservation);
    }
}
