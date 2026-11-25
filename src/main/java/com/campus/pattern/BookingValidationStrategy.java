package com.campus.pattern;

import java.time.LocalDateTime;

/** Strategy interface: interchangeable reservation duration policies. */
public interface BookingValidationStrategy {
    void validate(LocalDateTime start, LocalDateTime end);
}
