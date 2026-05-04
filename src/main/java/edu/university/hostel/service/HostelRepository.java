package edu.university.hostel.service;

import edu.university.hostel.model.Employee;
import edu.university.hostel.model.Payment;
import edu.university.hostel.model.Room;
import edu.university.hostel.model.Student;

import java.util.List;

public interface HostelRepository {
    List<Student> students();
    List<Employee> employees();
    List<Room> rooms();
    List<Payment> payments();

    Student saveStudent(Student student);
    Employee saveEmployee(Employee employee);
    Room saveRoom(Room room);
    Payment savePayment(Payment payment);

    void deleteStudent(int id);
    void deleteEmployee(int id);
}
