package com.campus.pattern;

import com.campus.domain.Reservation;
import com.campus.domain.ReservationStatus;

/** State interface: status-dependent cancellation behaviour. */
public interface ReservationState {
    ReservationStatus status();
    void cancel(Reservation reservation, String requestingStudentId);
}
