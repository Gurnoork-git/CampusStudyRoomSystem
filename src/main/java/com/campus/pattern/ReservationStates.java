package com.campus.pattern;

import com.campus.domain.ReservationStatus;

/** Maps persisted status values to their runtime State objects. */
public final class ReservationStates {
    private static final ReservationState CONFIRMED = new ConfirmedState();
    private static final ReservationState CANCELLED = new CancelledState();
    private ReservationStates() {}

    public static ReservationState forStatus(ReservationStatus status) {
        if (status == null) throw new IllegalArgumentException("Reservation status required");
        return switch (status) {
            case CONFIRMED -> CONFIRMED;
            case CANCELLED -> CANCELLED;
        };
    }
}
