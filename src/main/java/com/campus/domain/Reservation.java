package com.campus.domain;

import java.time.LocalDateTime;
import com.campus.pattern.ReservationStates;
import java.util.Objects;

/** A student's reservation of one room for a half-open time interval. */
public final class Reservation {
    private final String reservationId;
    private final String studentId;
    private final String roomId;
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private ReservationStatus status;

    /** Creates a confirmed reservation; service must first verify room availability. */
    public Reservation(String reservationId, String studentId, String roomId,
                       LocalDateTime startDateTime, LocalDateTime endDateTime) {
        this(reservationId, studentId, roomId, startDateTime, endDateTime,
                ReservationStatus.CONFIRMED);
    }

    /** Supports reconstruction from persisted storage. */
    public Reservation(String reservationId, String studentId, String roomId,
                       LocalDateTime startDateTime, LocalDateTime endDateTime,
                       ReservationStatus status) {
        this.reservationId = required(reservationId, "reservationId");
        this.studentId = required(studentId, "studentId");
        this.roomId = required(roomId, "roomId");
        this.startDateTime = Objects.requireNonNull(startDateTime, "startDateTime");
        this.endDateTime = Objects.requireNonNull(endDateTime, "endDateTime");
        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException("Reservation end must follow start");
        }
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getReservationId() { return reservationId; }
    public String getStudentId() { return studentId; }
    public String getRoomId() { return roomId; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public ReservationStatus getStatus() { return status; }
    public boolean isConfirmed() { return status == ReservationStatus.CONFIRMED; }

    /** Only confirmed reservations block the room; touching endpoints are allowed. */
    public boolean conflictsWith(String requestedRoomId,
                                 LocalDateTime start, LocalDateTime end) {
        if (requestedRoomId == null || start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Room and valid interval are required");
        }
        return isConfirmed() && roomId.equals(requestedRoomId)
                && start.isBefore(endDateTime) && startDateTime.isBefore(end);
    }

    /** State pattern delegates lifecycle-specific cancellation to the current state. */
    public void cancel(String requestingStudentId) {
        ReservationStates.forStatus(status).cancel(this, requestingStudentId);
    }

    /** Called only by the lifecycle state implementation after validation. */
    public void transitionTo(ReservationStatus nextStatus) {
        if (status != ReservationStatus.CONFIRMED || nextStatus != ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Invalid reservation status transition");
        }
        status = nextStatus;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    @Override public boolean equals(Object other) {
        return this == other || (other instanceof Reservation reservation
                && reservationId.equals(reservation.reservationId));
    }
    @Override public int hashCode() { return Objects.hash(reservationId); }
    @Override public String toString() {
        return reservationId + " | room " + roomId + " | " + startDateTime
                + " to " + endDateTime + " | " + status;
    }
}
