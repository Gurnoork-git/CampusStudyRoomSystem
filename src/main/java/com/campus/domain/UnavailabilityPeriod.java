package com.campus.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/** A time range during which a study room cannot be reserved. */
public final class UnavailabilityPeriod {
    private final LocalDateTime startDateTime;
    private final LocalDateTime endDateTime;
    private final String reason;

    public UnavailabilityPeriod(LocalDateTime startDateTime,
                                LocalDateTime endDateTime, String reason) {
        Objects.requireNonNull(startDateTime, "startDateTime");
        Objects.requireNonNull(endDateTime, "endDateTime");
        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException("Unavailability end must follow start");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason is required");
        }
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.reason = reason.trim();
    }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public String getReason() { return reason; }

    /** Half-open intervals [start,end): adjacent time ranges do not conflict. */
    public boolean overlaps(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("A valid time interval is required");
        }
        return start.isBefore(endDateTime) && startDateTime.isBefore(end);
    }
}
