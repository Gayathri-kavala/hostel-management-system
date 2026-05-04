package edu.university.hostel;

import edu.university.hostel.model.Employee;
import edu.university.hostel.model.Payment;
import edu.university.hostel.model.Room;
import edu.university.hostel.model.Student;
import edu.university.hostel.service.HostelRepository;
import edu.university.hostel.service.InMemoryHostelRepository;
import edu.university.hostel.service.MySqlHostelRepository;
import edu.university.hostel.ui.HostelDashboard;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;

public class HostelManagementApp extends Application {
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private HostelRepository repository;

    @Override
    public void start(Stage stage) {
        repository = createRepository();
        stage.setTitle("Hostel Management System");
        stage.setMinWidth(1120);
        stage.setMinHeight(720);
        stage.setScene(loginScene(stage));
        stage.show();
    }

    private Scene loginScene(Stage stage) {
        Label title = new Label("Hostel Management System");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label("University hostel administration");
        subtitle.getStyleClass().add("login-subtitle");

        TextField username = new TextField();
        username.setPromptText("Username");
        username.setText(ADMIN_USER);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setText(ADMIN_PASSWORD);

        Label error = new Label();
        error.getStyleClass().add("error-label");

        Button login = new Button("Login");
        login.setDefaultButton(true);
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(event -> {
            if (ADMIN_USER.equals(username.getText().trim()) && ADMIN_PASSWORD.equals(password.getText())) {
                stage.setScene(appScene());
                stage.centerOnScreen();
            } else {
                error.setText("Invalid login. Use admin / admin123.");
            }
        });

        VBox card = new VBox(14, title, subtitle, username, password, login, error);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(380);
        card.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane(card);
        root.getStyleClass().add("login-root");
        BorderPane.setAlignment(card, Pos.CENTER);
        BorderPane.setMargin(card, new Insets(40));

        Scene scene = new Scene(root, 1120, 720);
        scene.getStylesheets().add(stylesheet());
        return scene;
    }

    private Scene appScene() {
        HostelDashboard dashboard = new HostelDashboard(repository);
        Scene scene = new Scene(dashboard, 1200, 760);
        scene.getStylesheets().add(stylesheet());
        return scene;
    }

    private String stylesheet() {
        return HostelManagementApp.class.getResource("/styles.css").toExternalForm();
    }

    private HostelRepository seedData(HostelRepository repo) {
        repo.saveRoom(new Room("A-101", "Boys Block A", 4, 3));
        repo.saveRoom(new Room("A-102", "Boys Block A", 4, 2));
        repo.saveRoom(new Room("B-201", "Girls Block B", 3, 3));
        repo.saveRoom(new Room("C-301", "Staff Block", 2, 1));

        repo.saveStudent(new Student(0, "STU-1001", "Kiran Patel", "B.Tech CSE", "9876543210", "A-101", true, LocalDate.now().minusMonths(8)));
        repo.saveStudent(new Student(0, "STU-1002", "Meera Rao", "B.Tech ECE", "9876501234", "B-201", true, LocalDate.now().minusMonths(5)));
        repo.saveStudent(new Student(0, "STU-1003", "Arjun Singh", "MBA", "9876512345", "A-102", false, LocalDate.now().minusYears(1)));

        repo.saveEmployee(new Employee(0, "EMP-501", "Sonal Das", "Warden", "9988776655", "C-301", true));
        repo.saveEmployee(new Employee(0, "EMP-502", "Ramesh Kumar", "Cook", "9988700000", "C-301", true));

        repo.savePayment(new Payment(0, "STU-1001", "Mess Bill", new BigDecimal("2850.00"), LocalDate.now().minusDays(5)));
        repo.savePayment(new Payment(0, "STU-1002", "Hostel Fee", new BigDecimal("12000.00"), LocalDate.now().minusDays(14)));
        return repo;
    }

    private HostelRepository createRepository() {
        String url = System.getenv("HMS_DB_URL");
        String user = System.getenv("HMS_DB_USER");
        String password = System.getenv("HMS_DB_PASSWORD");
        if (url != null && !url.isBlank()) {
            try {
                MySqlHostelRepository mysql = new MySqlHostelRepository(url, user, password);
                mysql.initializeSchema();
                return mysql;
            } catch (RuntimeException ex) {
                System.err.println("MySQL connection failed. Starting demo mode instead: " + ex.getMessage());
            }
        }
        return seedData(new InMemoryHostelRepository());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
