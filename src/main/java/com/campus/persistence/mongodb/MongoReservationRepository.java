package com.campus.persistence.mongodb;

import com.campus.domain.Reservation;
import com.campus.domain.ReservationStatus;
import com.campus.repository.ReservationRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import static com.mongodb.client.model.Filters.*;

/** MongoDB adapter for reservation records and active-interval lookups. */
public final class MongoReservationRepository implements ReservationRepository {
    private final MongoCollection<Document> collection;

    public MongoReservationRepository(MongoDatabase database) {
        this.collection = Objects.requireNonNull(database).getCollection("reservations");
    }

    @Override public Optional<Reservation> findById(String reservationId) {
        Document doc = collection.find(eq("_id", reservationId)).first();
        return doc == null ? Optional.empty() : Optional.of(fromDocument(doc));
    }

    @Override public List<Reservation> findByStudent(String studentId) {
        List<Reservation> result = new ArrayList<>();
        for (Document doc : collection.find(eq("studentId", studentId))) result.add(fromDocument(doc));
        return result;
    }

    @Override public List<Reservation> findActiveOverlapping(String roomId, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("Valid reservation interval required");
        }
        // ISO-8601 LocalDateTime strings sort chronologically; same time zone convention is required.
        List<Reservation> result = new ArrayList<>();
        for (Document doc : collection.find(and(eq("roomId", roomId),
                eq("status", ReservationStatus.CONFIRMED.name()),
                lt("start", end.toString()), gt("end", start.toString())))) {
            result.add(fromDocument(doc));
        }
        return result;
    }

    @Override public void save(Reservation reservation) {
        Objects.requireNonNull(reservation);
        Document doc = new Document("_id", reservation.getReservationId())
                .append("studentId", reservation.getStudentId())
                .append("roomId", reservation.getRoomId())
                .append("start", reservation.getStartDateTime().toString())
                .append("end", reservation.getEndDateTime().toString())
                .append("status", reservation.getStatus().name());
        collection.replaceOne(eq("_id", reservation.getReservationId()), doc,
                new ReplaceOptions().upsert(true));
    }

    private Reservation fromDocument(Document doc) {
        return new Reservation(doc.getString("_id"), doc.getString("studentId"),
                doc.getString("roomId"), LocalDateTime.parse(doc.getString("start")),
                LocalDateTime.parse(doc.getString("end")),
                ReservationStatus.valueOf(doc.getString("status")));
    }
}
