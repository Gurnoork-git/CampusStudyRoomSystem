package com.campus.service;

import com.campus.domain.CampusAdministrator;
import com.campus.domain.StudyRoom;
import com.campus.domain.UnavailabilityPeriod;
import com.campus.repository.ReservationRepository;
import com.campus.repository.StudyRoomRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;

/** F6: Campus staff manage rooms and maintenance periods. */
public final class RoomManagementService {
    private final StudyRoomRepository rooms;
    private final ReservationRepository reservations;

    public RoomManagementService(StudyRoomRepository rooms, ReservationRepository reservations) {
        this.rooms = Objects.requireNonNull(rooms, "rooms");
        this.reservations = Objects.requireNonNull(reservations, "reservations");
    }

    public StudyRoom addRoom(CampusAdministrator admin, String roomId, String location,
                             int capacity, Collection<String> features) {
        Objects.requireNonNull(admin, "Administrator required");
        if (rooms.findById(roomId).isPresent()) throw new IllegalArgumentException("Room already exists");
        StudyRoom room = new StudyRoom(roomId, location, capacity, features);
        rooms.save(room);
        return room;
    }

    public StudyRoom updateRoom(CampusAdministrator admin, String roomId, String location,
                                int capacity, Collection<String> features) {
        Objects.requireNonNull(admin, "Administrator required");
        StudyRoom room = findRoom(roomId);
        room.updateDetails(location, capacity, features);
        rooms.save(room);
        return room;
    }

    /** Reject maintenance that would disrupt an existing confirmed reservation. */
    public StudyRoom addMaintenance(CampusAdministrator admin, String roomId,
                                    LocalDateTime start, LocalDateTime end, String reason) {
        Objects.requireNonNull(admin, "Administrator required");
        ReservationService.validateInterval(start, end);
        StudyRoom room = findRoom(roomId);
        if (!reservations.findActiveOverlapping(roomId, start, end).isEmpty()) {
            throw new IllegalStateException("Maintenance overlaps an existing confirmed reservation");
        }
        room.addUnavailabilityPeriod(new UnavailabilityPeriod(start, end, reason));
        rooms.save(room);
        return room;
    }

    private StudyRoom findRoom(String roomId) {
        return rooms.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
    }
}
