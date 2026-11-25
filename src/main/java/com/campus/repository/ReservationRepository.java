package com.campus.repository;

import com.campus.domain.Reservation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Persistence boundary for reservation records. */
public interface ReservationRepository {
    Optional<Reservation> findById(String reservationId);
    List<Reservation> findByStudent(String studentId);
    List<Reservation> findActiveOverlapping(String roomId, LocalDateTime start, LocalDateTime end);
    void save(Reservation reservation);
}
