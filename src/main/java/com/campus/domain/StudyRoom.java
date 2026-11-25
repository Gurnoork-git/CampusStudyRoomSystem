package com.campus.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Campus study room with capacity, features, and maintenance windows. */
public final class StudyRoom {
    private final String roomId;
    private String location;
    private int capacity;
    private final Set<String> features = new LinkedHashSet<>();
    private final List<UnavailabilityPeriod> unavailabilityPeriods = new ArrayList<>();

    public StudyRoom(String roomId, String location, int capacity,
                     Collection<String> features) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("roomId is required");
        }
        this.roomId = roomId.trim();
        updateDetails(location, capacity, features);
    }

    public String getRoomId() { return roomId; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }
    public Set<String> getFeatures() { return Collections.unmodifiableSet(features); }
    public List<UnavailabilityPeriod> getUnavailabilityPeriods() {
        return Collections.unmodifiableList(unavailabilityPeriods);
    }

    public void updateDetails(String location, int capacity, Collection<String> features) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        Objects.requireNonNull(features, "features");
        Set<String> updatedFeatures = new LinkedHashSet<>();
        for (String feature : features) {
            if (feature == null || feature.isBlank()) {
                throw new IllegalArgumentException("Feature names must not be blank");
            }
            updatedFeatures.add(feature.trim());
        }
        this.location = location.trim();
        this.capacity = capacity;
        this.features.clear();
        this.features.addAll(updatedFeatures);
    }

    /** Service must first check this period against existing confirmed reservations. */
    public void addUnavailabilityPeriod(UnavailabilityPeriod period) {
        Objects.requireNonNull(period, "period");
        for (UnavailabilityPeriod existing : unavailabilityPeriods) {
            if (existing.overlaps(period.getStartDateTime(), period.getEndDateTime())) {
                throw new IllegalArgumentException("Maintenance periods cannot overlap");
            }
        }
        unavailabilityPeriods.add(period);
    }

    public boolean isUnavailableDuring(LocalDateTime start, LocalDateTime end) {
        return unavailabilityPeriods.stream().anyMatch(period -> period.overlaps(start, end));
    }

    @Override public boolean equals(Object other) {
        return this == other || (other instanceof StudyRoom room && roomId.equals(room.roomId));
    }
    @Override public int hashCode() { return Objects.hash(roomId); }
    @Override public String toString() {
        return roomId + " | " + location + " | capacity " + capacity;
    }
}
