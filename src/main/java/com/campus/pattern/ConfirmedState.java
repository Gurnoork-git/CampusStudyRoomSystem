package com.campus.pattern;

import com.campus.domain.Reservation;
import com.campus.domain.ReservationStatus;

/** Confirmed reservations can transition to CANCELLED when the owner requests it. */
public final class ConfirmedState implements ReservationState {
    @Override public ReservationStatus status() { return ReservationStatus.CONFIRMED; }

    @Override public void cancel(Reservation reservation, String requestingStudentId) {
        if (!reservation.getStudentId().equals(requestingStudentId)) {
            throw new IllegalStateException("Only the reservation owner may cancel it");
        }
        reservation.transitionTo(ReservationStatus.CANCELLED);
    }
}
