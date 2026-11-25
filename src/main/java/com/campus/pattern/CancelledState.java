package com.campus.pattern;

import com.campus.domain.Reservation;
import com.campus.domain.ReservationStatus;

/** Terminal state: a cancelled reservation cannot be cancelled again. */
public final class CancelledState implements ReservationState {
    @Override public ReservationStatus status() { return ReservationStatus.CANCELLED; }

    @Override public void cancel(Reservation reservation, String requestingStudentId) {
        if (!reservation.getStudentId().equals(requestingStudentId)) {
            throw new IllegalStateException("Only the reservation owner may cancel it");
        }
        throw new IllegalStateException("Reservation has already been cancelled");
    }
}
