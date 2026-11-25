package com.campus.repository.memory;

import com.campus.domain.Student;
import com.campus.repository.StudentRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Temporary adapter; data disappears when the process exits. */
public final class InMemoryStudentRepository implements StudentRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();

    @Override public Optional<Student> findById(String studentId) {
        return Optional.ofNullable(students.get(studentId));
    }
    @Override public void save(Student student) {
        Objects.requireNonNull(student, "student");
        students.put(student.getStudentId(), student);
    }
}
