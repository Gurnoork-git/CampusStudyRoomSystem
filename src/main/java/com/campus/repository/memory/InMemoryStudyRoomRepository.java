package com.campus.repository.memory;

import com.campus.domain.StudyRoom;
import com.campus.repository.StudyRoomRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Temporary adapter; MongoDB implementation will replace this in Step 13. */
public final class InMemoryStudyRoomRepository implements StudyRoomRepository {
    private final Map<String, StudyRoom> rooms = new LinkedHashMap<>();

    @Override public Optional<StudyRoom> findById(String roomId) {
        return Optional.ofNullable(rooms.get(roomId));
    }
    @Override public List<StudyRoom> findAll() {
        return new ArrayList<>(rooms.values());
    }
    @Override public void save(StudyRoom room) {
        Objects.requireNonNull(room, "room");
        rooms.put(room.getRoomId(), room);
    }
}
