package edu.university.hostel.service;

import edu.university.hostel.model.Employee;
import edu.university.hostel.model.Payment;
import edu.university.hostel.model.Room;
import edu.university.hostel.model.Student;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlHostelRepository implements HostelRepository {
    private final String url;
    private final String user;
    private final String password;

    public MySqlHostelRepository(String url, String user, String password) {
        this.url = url;
        this.user = user == null ? "" : user;
        this.password = password == null ? "" : password;
    }

    public void initializeSchema() {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS students (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        student_id VARCHAR(30) NOT NULL UNIQUE,
                        name VARCHAR(120) NOT NULL,
                        course VARCHAR(80) NOT NULL,
                        phone VARCHAR(20) NOT NULL,
                        room_no VARCHAR(20) NOT NULL,
                        active BOOLEAN NOT NULL DEFAULT TRUE,
                        joining_date DATE NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS employees (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        employee_id VARCHAR(30) NOT NULL UNIQUE,
                        name VARCHAR(120) NOT NULL,
                        role VARCHAR(80) NOT NULL,
                        phone VARCHAR(20) NOT NULL,
                        room_no VARCHAR(20) NOT NULL,
                        active BOOLEAN NOT NULL DEFAULT TRUE
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS rooms (
                        room_no VARCHAR(20) PRIMARY KEY,
                        block VARCHAR(80) NOT NULL,
                        capacity INT NOT NULL,
                        occupied INT NOT NULL DEFAULT 0
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS payments (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        person_id VARCHAR(30) NOT NULL,
                        bill_type VARCHAR(80) NOT NULL,
                        amount DECIMAL(10, 2) NOT NULL,
                        paid_on DATE NOT NULL
                    )
                    """);
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to initialize MySQL schema", ex);
        }
    }

    @Override
    public List<Student> students() {
        List<Student> rows = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM students ORDER BY id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                rows.add(new Student(rs.getInt("id"), rs.getString("student_id"), rs.getString("name"),
                        rs.getString("course"), rs.getString("phone"), rs.getString("room_no"),
                        rs.getBoolean("active"), rs.getDate("joining_date").toLocalDate()));
            }
            return rows;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load students", ex);
        }
    }

    @Override
    public List<Employee> employees() {
        List<Employee> rows = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM employees ORDER BY id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                rows.add(new Employee(rs.getInt("id"), rs.getString("employee_id"), rs.getString("name"),
                        rs.getString("role"), rs.getString("phone"), rs.getString("room_no"), rs.getBoolean("active")));
            }
            return rows;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load employees", ex);
        }
    }

    @Override
    public List<Room> rooms() {
        List<Room> rows = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM rooms ORDER BY room_no");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                rows.add(new Room(rs.getString("room_no"), rs.getString("block"), rs.getInt("capacity"), rs.getInt("occupied")));
            }
            return rows;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load rooms", ex);
        }
    }

    @Override
    public List<Payment> payments() {
        List<Payment> rows = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM payments ORDER BY id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                rows.add(new Payment(rs.getInt("id"), rs.getString("person_id"), rs.getString("bill_type"),
                        rs.getBigDecimal("amount"), rs.getDate("paid_on").toLocalDate()));
            }
            return rows;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load payments", ex);
        }
    }

    @Override
    public Student saveStudent(Student student) {
        if (student.id() == 0) {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement("""
                         INSERT INTO students (student_id, name, course, phone, room_no, active, joining_date)
                         VALUES (?, ?, ?, ?, ?, ?, ?)
                         """, Statement.RETURN_GENERATED_KEYS)) {
                setStudent(statement, student);
                statement.executeUpdate();
                return student.withId(generatedId(statement));
            } catch (SQLException ex) {
                throw new IllegalStateException("Unable to save student", ex);
            }
        }
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("""
                     UPDATE students SET student_id=?, name=?, course=?, phone=?, room_no=?, active=?, joining_date=?
                     WHERE id=?
                     """)) {
            setStudent(statement, student);
            statement.setInt(8, student.id());
            statement.executeUpdate();
            return student;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to update student", ex);
        }
    }

    @Override
    public Employee saveEmployee(Employee employee) {
        if (employee.id() == 0) {
            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement("""
                         INSERT INTO employees (employee_id, name, role, phone, room_no, active)
                         VALUES (?, ?, ?, ?, ?, ?)
                         """, Statement.RETURN_GENERATED_KEYS)) {
                setEmployee(statement, employee);
                statement.executeUpdate();
                return employee.withId(generatedId(statement));
            } catch (SQLException ex) {
                throw new IllegalStateException("Unable to save employee", ex);
            }
        }
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("""
                     UPDATE employees SET employee_id=?, name=?, role=?, phone=?, room_no=?, active=?
                     WHERE id=?
                     """)) {
            setEmployee(statement, employee);
            statement.setInt(7, employee.id());
            statement.executeUpdate();
            return employee;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to update employee", ex);
        }
    }

    @Override
    public Room saveRoom(Room room) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO rooms (room_no, block, capacity, occupied)
                     VALUES (?, ?, ?, ?)
                     ON DUPLICATE KEY UPDATE block=VALUES(block), capacity=VALUES(capacity), occupied=VALUES(occupied)
                     """)) {
            statement.setString(1, room.roomNo());
            statement.setString(2, room.block());
            statement.setInt(3, room.capacity());
            statement.setInt(4, room.occupied());
            statement.executeUpdate();
            return room;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save room", ex);
        }
    }

    @Override
    public Payment savePayment(Payment payment) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO payments (person_id, bill_type, amount, paid_on)
                     VALUES (?, ?, ?, ?)
                     """, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, payment.personId());
            statement.setString(2, payment.billType());
            statement.setBigDecimal(3, payment.amount() == null ? BigDecimal.ZERO : payment.amount());
            statement.setDate(4, Date.valueOf(payment.paidOn()));
            statement.executeUpdate();
            return payment.withId(generatedId(statement));
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save payment", ex);
        }
    }

    @Override
    public void deleteStudent(int id) {
        deleteById("students", id);
    }

    @Override
    public void deleteEmployee(int id) {
        deleteById("employees", id);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void setStudent(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.studentId());
        statement.setString(2, student.name());
        statement.setString(3, student.course());
        statement.setString(4, student.phone());
        statement.setString(5, student.roomNo());
        statement.setBoolean(6, student.active());
        statement.setDate(7, Date.valueOf(student.joiningDate()));
    }

    private void setEmployee(PreparedStatement statement, Employee employee) throws SQLException {
        statement.setString(1, employee.employeeId());
        statement.setString(2, employee.name());
        statement.setString(3, employee.role());
        statement.setString(4, employee.phone());
        statement.setString(5, employee.roomNo());
        statement.setBoolean(6, employee.active());
    }

    private int generatedId(PreparedStatement statement) throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    private void deleteById(String table, int id) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM " + table + " WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to delete row", ex);
        }
    }
}
