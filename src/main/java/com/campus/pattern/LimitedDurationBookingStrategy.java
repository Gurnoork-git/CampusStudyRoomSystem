package com.campus.pattern;

import java.time.Duration;
import java.time.LocalDateTime;

/** Optional alternative policy: cap the duration without changing services. */
public final class LimitedDurationBookingStrategy implements BookingValidationStrategy {
    private final Duration maximumDuration;
    private final BookingValidationStrategy base = new StandardBookingStrategy();

    public LimitedDurationBookingStrategy(Duration maximumDuration) {
        if (maximumDuration == null || maximumDuration.isNegative() || maximumDuration.isZero()) {
            throw new IllegalArgumentException("Maximum duration must be positive");
        }
        this.maximumDuration = maximumDuration;
    }

    @Override public void validate(LocalDateTime start, LocalDateTime end) {
        base.validate(start, end);
        if (Duration.between(start, end).compareTo(maximumDuration) > 0) {
            throw new IllegalArgumentException("Reservation exceeds maximum duration of " + maximumDuration);
        }
    }
}
