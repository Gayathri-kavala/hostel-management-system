package edu.university.hostel.model;

public record Employee(
        int id,
        String employeeId,
        String name,
        String role,
        String phone,
        String roomNo,
        boolean active
) {
    public Employee withId(int newId) {
        return new Employee(newId, employeeId, name, role, phone, roomNo, active);
    }
}
