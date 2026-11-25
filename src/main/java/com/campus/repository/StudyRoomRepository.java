package com.campus.repository;

import com.campus.domain.StudyRoom;
import java.util.List;
import java.util.Optional;

/** Persistence boundary for room records (including maintenance periods). */
public interface StudyRoomRepository {
    Optional<StudyRoom> findById(String roomId);
    List<StudyRoom> findAll();
    void save(StudyRoom room);
}
