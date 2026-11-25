package com.campus.persistence.mongodb;

import com.campus.domain.StudyRoom;
import com.campus.domain.UnavailabilityPeriod;
import com.campus.repository.StudyRoomRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import static com.mongodb.client.model.Filters.eq;

/** Persists rooms and their embedded maintenance periods in the rooms collection. */
public final class MongoStudyRoomRepository implements StudyRoomRepository {
    private final MongoCollection<Document> collection;

    public MongoStudyRoomRepository(MongoDatabase database) {
        this.collection = Objects.requireNonNull(database).getCollection("rooms");
    }

    @Override public Optional<StudyRoom> findById(String roomId) {
        Document doc = collection.find(eq("_id", roomId)).first();
        return doc == null ? Optional.empty() : Optional.of(fromDocument(doc));
    }

    @Override public List<StudyRoom> findAll() {
        List<StudyRoom> results = new ArrayList<>();
        for (Document doc : collection.find()) results.add(fromDocument(doc));
        return results;
    }

    @Override public void save(StudyRoom room) {
        Objects.requireNonNull(room);
        List<Document> maintenance = new ArrayList<>();
        for (UnavailabilityPeriod period : room.getUnavailabilityPeriods()) {
            maintenance.add(new Document("start", period.getStartDateTime().toString())
                    .append("end", period.getEndDateTime().toString())
                    .append("reason", period.getReason()));
        }
        Document doc = new Document("_id", room.getRoomId())
                .append("location", room.getLocation())
                .append("capacity", room.getCapacity())
                .append("features", new ArrayList<>(room.getFeatures()))
                .append("maintenance", maintenance);
        collection.replaceOne(eq("_id", room.getRoomId()), doc, new ReplaceOptions().upsert(true));
    }

    private StudyRoom fromDocument(Document doc) {
        List<String> features = doc.getList("features", String.class);
        StudyRoom room = new StudyRoom(doc.getString("_id"), doc.getString("location"),
                doc.getInteger("capacity"), features == null ? List.of() : features);
        List<Document> maintenance = doc.getList("maintenance", Document.class);
        if (maintenance != null) {
            for (Document item : maintenance) {
                room.addUnavailabilityPeriod(new UnavailabilityPeriod(
                        LocalDateTime.parse(item.getString("start")),
                        LocalDateTime.parse(item.getString("end")), item.getString("reason")));
            }
        }
        return room;
    }
}
