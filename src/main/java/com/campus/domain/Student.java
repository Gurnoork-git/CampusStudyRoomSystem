package com.campus.domain;

import java.util.Objects;

/** A student who can create and own room reservations. */
public final class Student {
    private final String studentId;
    private final String name;

    public Student(String studentId, String name) {
        this.studentId = required(studentId, "studentId");
        this.name = required(name, "name");
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    @Override public boolean equals(Object other) {
        return this == other || (other instanceof Student student
                && studentId.equals(student.studentId));
    }
    @Override public int hashCode() { return Objects.hash(studentId); }
    @Override public String toString() { return name + " (" + studentId + ")"; }
}
