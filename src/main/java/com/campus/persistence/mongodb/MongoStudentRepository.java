package com.campus.persistence.mongodb;

import com.campus.domain.Student;
import com.campus.repository.StudentRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import java.util.Objects;
import java.util.Optional;
import static com.mongodb.client.model.Filters.eq;

/** MongoDB adapter for StudentRepository. Domain services never use MongoDB APIs. */
public final class MongoStudentRepository implements StudentRepository {
    private final MongoCollection<Document> collection;

    public MongoStudentRepository(MongoDatabase database) {
        this.collection = Objects.requireNonNull(database).getCollection("students");
    }

    @Override public Optional<Student> findById(String studentId) {
        Document doc = collection.find(eq("_id", studentId)).first();
        return doc == null ? Optional.empty() : Optional.of(new Student(doc.getString("_id"), doc.getString("name")));
    }

    @Override public void save(Student student) {
        Objects.requireNonNull(student);
        collection.replaceOne(eq("_id", student.getStudentId()),
                new Document("_id", student.getStudentId()).append("name", student.getName()),
                new ReplaceOptions().upsert(true));
    }
}
