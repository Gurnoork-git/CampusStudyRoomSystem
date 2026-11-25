package com.campus.repository;

import com.campus.domain.Student;
import java.util.Optional;

/** Persistence boundary for student records. */
public interface StudentRepository {
    Optional<Student> findById(String studentId);
    void save(Student student);
}
