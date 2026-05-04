package edu.university.hostel.model;

public record Room(
        String roomNo,
        String block,
        int capacity,
        int occupied
) {
    public Room withOccupied(int newOccupied) {
        return new Room(roomNo, block, capacity, newOccupied);
    }
}
