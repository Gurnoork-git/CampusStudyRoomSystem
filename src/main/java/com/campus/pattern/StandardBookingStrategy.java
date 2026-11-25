package com.campus.pattern;

import java.time.LocalDateTime;

/** Default policy: a valid positive-length interval, matching existing requirements. */
public final class StandardBookingStrategy implements BookingValidationStrategy {
    @Override public void validate(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
    }
}
