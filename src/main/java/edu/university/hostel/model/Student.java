package edu.university.hostel.model;

import java.time.LocalDate;

public record Student(
        int id,
        String studentId,
        String name,
        String course,
        String phone,
        String roomNo,
        boolean active,
        LocalDate joiningDate
) {
    public Student withId(int newId) {
        return new Student(newId, studentId, name, course, phone, roomNo, active, joiningDate);
    }
}
