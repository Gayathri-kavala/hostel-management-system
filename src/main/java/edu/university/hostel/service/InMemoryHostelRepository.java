package edu.university.hostel.service;

import edu.university.hostel.model.Employee;
import edu.university.hostel.model.Payment;
import edu.university.hostel.model.Room;
import edu.university.hostel.model.Student;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHostelRepository implements HostelRepository {
    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private final Map<Integer, Employee> employees = new LinkedHashMap<>();
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Map<Integer, Payment> payments = new LinkedHashMap<>();
    private int studentSequence = 1;
    private int employeeSequence = 1;
    private int paymentSequence = 1;

    @Override
    public List<Student> students() {
        return students.values().stream().sorted(Comparator.comparing(Student::id)).toList();
    }

    @Override
    public List<Employee> employees() {
        return employees.values().stream().sorted(Comparator.comparing(Employee::id)).toList();
    }

    @Override
    public List<Room> rooms() {
        return new ArrayList<>(rooms.values());
    }

    @Override
    public List<Payment> payments() {
        return payments.values().stream().sorted(Comparator.comparing(Payment::id)).toList();
    }

    @Override
    public Student saveStudent(Student student) {
        Student saved = student.id() == 0 ? student.withId(studentSequence++) : student;
        students.put(saved.id(), saved);
        return saved;
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        Employee saved = employee.id() == 0 ? employee.withId(employeeSequence++) : employee;
        employees.put(saved.id(), saved);
        return saved;
    }

    @Override
    public Room saveRoom(Room room) {
        rooms.put(room.roomNo(), room);
        return room;
    }

    @Override
    public Payment savePayment(Payment payment) {
        Payment saved = payment.id() == 0 ? payment.withId(paymentSequence++) : payment;
        payments.put(saved.id(), saved);
        return saved;
    }

    @Override
    public void deleteStudent(int id) {
        students.remove(id);
    }

    @Override
    public void deleteEmployee(int id) {
        employees.remove(id);
    }
}
