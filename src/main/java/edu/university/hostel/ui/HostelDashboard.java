package edu.university.hostel.ui;

import edu.university.hostel.model.Employee;
import edu.university.hostel.model.Payment;
import edu.university.hostel.model.Room;
import edu.university.hostel.model.Student;
import edu.university.hostel.service.HostelRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Predicate;

public class HostelDashboard extends BorderPane {
    private final HostelRepository repository;
    private final ObservableList<Student> studentRows = FXCollections.observableArrayList();
    private final ObservableList<Employee> employeeRows = FXCollections.observableArrayList();
    private final ObservableList<Room> roomRows = FXCollections.observableArrayList();
    private final ObservableList<Payment> paymentRows = FXCollections.observableArrayList();
    private final Label stats = new Label();
    private final Label livingStudentsValue = new Label();
    private final Label leavedStudentsValue = new Label();
    private final Label livingEmployeesValue = new Label();
    private final Label paymentValue = new Label();

    public HostelDashboard(HostelRepository repository) {
        this.repository = repository;
        getStyleClass().add("app-root");
        setTop(header());
        setCenter(tabs());
        refreshAll();
    }

    private VBox header() {
        Label title = new Label("BITM Hostel Command Center");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Admissions, residents, rooms, and payments in one desk");
        subtitle.getStyleClass().add("app-subtitle");

        stats.getStyleClass().add("stats-label");

        Label badge = new Label("ADMIN DESK");
        badge.getStyleClass().add("header-badge");

        VBox titleBlock = new VBox(4, title, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(18, titleBlock, spacer, stats, badge);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox header = new VBox(row);
        header.getStyleClass().add("app-header");
        return header;
    }

    private TabPane tabs() {
        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                tab("Dashboard", dashboardView()),
                tab("Students", studentsView()),
                tab("Employees", employeesView()),
                tab("Rooms", roomsView()),
                tab("Payments", paymentsView()),
                tab("Scan ID", scanView())
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }

    private Tab tab(String title, javafx.scene.Node content) {
        Tab tab = new Tab(title);
        tab.setContent(content);
        return tab;
    }

    private VBox dashboardView() {
        VBox livingStudents = metric("Living Students", livingStudentsValue, "Currently staying");
        VBox leavedStudents = metric("Leaved Students", leavedStudentsValue, "Past hostel records");
        VBox livingEmployees = metric("Living Employees", livingEmployeesValue, "Staff accommodation");
        VBox payments = metric("Payments", paymentValue, "Fee receipts");

        HBox metrics = new HBox(16, livingStudents, leavedStudents, livingEmployees, payments);
        metrics.getStyleClass().add("metric-row");

        Label searchLabel = new Label("Complete Database Search");
        searchLabel.getStyleClass().add("section-title");
        TextField search = new TextField();
        search.setPromptText("Search by ID, name, room, role, course, or phone");
        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(textArrayColumn("Type", 0));
        table.getColumns().add(textArrayColumn("ID", 1));
        table.getColumns().add(textArrayColumn("Name", 2));
        table.getColumns().add(textArrayColumn("Details", 3));

        Label actionTitle = new Label("Quick Desk");
        actionTitle.getStyleClass().add("section-title");
        Label actions = new Label("""
                Register new admission
                Update room allocation
                Receive mess bill
                Search registration by scanned ID
                Review living and leaved records
                """);
        actions.getStyleClass().add("quick-actions");

        Runnable updateSearch = () -> table.setItems(FXCollections.observableArrayList(searchRows(search.getText())));
        search.textProperty().addListener((obs, old, value) -> updateSearch.run());
        updateSearch.run();

        VBox searchPanel = new VBox(14, searchLabel, search, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox sidePanel = new VBox(14, actionTitle, actions);
        sidePanel.getStyleClass().add("side-panel");
        sidePanel.setMinWidth(260);

        HBox databaseArea = new HBox(18, searchPanel, sidePanel);
        HBox.setHgrow(searchPanel, Priority.ALWAYS);

        VBox content = new VBox(20, metrics, databaseArea);
        content.setPadding(new Insets(22));
        return content;
    }

    private VBox metric(String caption, Label value, String note) {
        Label title = new Label(caption);
        title.getStyleClass().add("metric-title");
        value.getStyleClass().add("metric-value");
        Label detail = new Label(note);
        detail.getStyleClass().add("metric-note");
        VBox card = new VBox(8, title, value, detail);
        card.getStyleClass().add("metric-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private ObservableList<String[]> searchRows(String query) {
        String term = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();
        ObservableList<String[]> rows = FXCollections.observableArrayList();
        for (Student student : repository.students()) {
            String haystack = (student.studentId() + student.name() + student.course() + student.phone() + student.roomNo()).toLowerCase(Locale.ROOT);
            if (term.isBlank() || haystack.contains(term)) {
                rows.add(new String[]{"Student", student.studentId(), student.name(), student.course() + " | Room " + student.roomNo()});
            }
        }
        for (Employee employee : repository.employees()) {
            String haystack = (employee.employeeId() + employee.name() + employee.role() + employee.phone() + employee.roomNo()).toLowerCase(Locale.ROOT);
            if (term.isBlank() || haystack.contains(term)) {
                rows.add(new String[]{"Employee", employee.employeeId(), employee.name(), employee.role() + " | Room " + employee.roomNo()});
            }
        }
        return rows;
    }

    private VBox studentsView() {
        TableView<Student> table = new TableView<>(studentRows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().addAll(
                column("Student ID", Student::studentId),
                column("Name", Student::name),
                column("Course", Student::course),
                column("Phone", Student::phone),
                column("Room", Student::roomNo),
                column("Status", student -> student.active() ? "Living" : "Leaved")
        );

        TextField studentId = field("Student ID");
        TextField name = field("Full name");
        TextField course = field("Course");
        TextField phone = field("Phone");
        TextField room = field("Room no");
        CheckBox active = new CheckBox("Living in hostel");
        active.setSelected(true);
        DatePicker joiningDate = new DatePicker(LocalDate.now());

        Button save = new Button("Register / Update Student");
        save.setOnAction(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            int id = selected == null ? 0 : selected.id();
            repository.saveStudent(new Student(id, studentId.getText(), name.getText(), course.getText(), phone.getText(), room.getText(), active.isSelected(), joiningDate.getValue()));
            refreshAll();
            clear(studentId, name, course, phone, room);
        });

        Button delete = new Button("Delete Student");
        delete.setOnAction(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                repository.deleteStudent(selected.id());
                refreshAll();
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                studentId.setText(selected.studentId());
                name.setText(selected.name());
                course.setText(selected.course());
                phone.setText(selected.phone());
                room.setText(selected.roomNo());
                active.setSelected(selected.active());
                joiningDate.setValue(selected.joiningDate());
            }
        });

        return masterDetail(table, form("Student Registration", studentId, name, course, phone, room, joiningDate, active, save, delete));
    }

    private VBox employeesView() {
        TableView<Employee> table = new TableView<>(employeeRows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().addAll(
                column("Employee ID", Employee::employeeId),
                column("Name", Employee::name),
                column("Role", Employee::role),
                column("Phone", Employee::phone),
                column("Room", Employee::roomNo),
                column("Status", employee -> employee.active() ? "Living" : "Leaved")
        );

        TextField employeeId = field("Employee ID");
        TextField name = field("Full name");
        TextField role = field("Role");
        TextField phone = field("Phone");
        TextField room = field("Room no");
        CheckBox active = new CheckBox("Living in hostel");
        active.setSelected(true);

        Button save = new Button("Register / Update Employee");
        save.setOnAction(event -> {
            Employee selected = table.getSelectionModel().getSelectedItem();
            int id = selected == null ? 0 : selected.id();
            repository.saveEmployee(new Employee(id, employeeId.getText(), name.getText(), role.getText(), phone.getText(), room.getText(), active.isSelected()));
            refreshAll();
            clear(employeeId, name, role, phone, room);
        });

        Button delete = new Button("Delete Employee");
        delete.setOnAction(event -> {
            Employee selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                repository.deleteEmployee(selected.id());
                refreshAll();
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                employeeId.setText(selected.employeeId());
                name.setText(selected.name());
                role.setText(selected.role());
                phone.setText(selected.phone());
                room.setText(selected.roomNo());
                active.setSelected(selected.active());
            }
        });

        return masterDetail(table, form("Employee Registration", employeeId, name, role, phone, room, active, save, delete));
    }

    private VBox roomsView() {
        TableView<Room> table = new TableView<>(roomRows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().addAll(
                column("Room No", Room::roomNo),
                column("Block", Room::block),
                column("Capacity", room -> String.valueOf(room.capacity())),
                column("Occupied", room -> String.valueOf(room.occupied())),
                column("Available", room -> String.valueOf(room.capacity() - room.occupied()))
        );

        TextField roomNo = field("Room no");
        TextField block = field("Block");
        TextField capacity = field("Capacity");
        TextField occupied = field("Occupied");
        Button save = new Button("Save Room");
        save.setOnAction(event -> {
            repository.saveRoom(new Room(roomNo.getText(), block.getText(), parseInt(capacity.getText()), parseInt(occupied.getText())));
            refreshAll();
            clear(roomNo, block, capacity, occupied);
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                roomNo.setText(selected.roomNo());
                block.setText(selected.block());
                capacity.setText(String.valueOf(selected.capacity()));
                occupied.setText(String.valueOf(selected.occupied()));
            }
        });

        return masterDetail(table, form("Room Adjustment", roomNo, block, capacity, occupied, save));
    }

    private VBox paymentsView() {
        TableView<Payment> table = new TableView<>(paymentRows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().addAll(
                column("Person ID", Payment::personId),
                column("Bill Type", Payment::billType),
                column("Amount", payment -> "Rs. " + payment.amount()),
                column("Paid On", payment -> payment.paidOn().toString())
        );

        TextField personId = field("Student / Employee ID");
        ComboBox<String> billType = new ComboBox<>(FXCollections.observableArrayList("Mess Bill", "Hostel Fee", "Room Fine", "Maintenance"));
        billType.setPromptText("Bill type");
        TextField amount = field("Amount");
        DatePicker paidOn = new DatePicker(LocalDate.now());
        Button receive = new Button("Receive Payment");
        receive.setOnAction(event -> {
            repository.savePayment(new Payment(0, personId.getText(), billType.getValue(), new BigDecimal(amount.getText()), paidOn.getValue()));
            refreshAll();
            clear(personId, amount);
            billType.getSelectionModel().clearSelection();
        });

        return masterDetail(table, form("Payment Entry", personId, billType, amount, paidOn, receive));
    }

    private VBox scanView() {
        Label title = new Label("Scan Student / Employee ID");
        title.getStyleClass().add("section-title");

        TextField idField = field("Enter scanned ID, for example STU-1001");
        Button scan = new Button("Get Registration");
        Label result = new Label("Registration details will appear here.");
        result.getStyleClass().add("scan-result");

        scan.setOnAction(event -> {
            String id = idField.getText().trim();
            repository.students().stream()
                    .filter(student -> student.studentId().equalsIgnoreCase(id))
                    .findFirst()
                    .ifPresentOrElse(
                            student -> result.setText("Student: " + student.name() + "\nCourse: " + student.course()
                                    + "\nPhone: " + student.phone() + "\nRoom: " + student.roomNo()
                                    + "\nStatus: " + (student.active() ? "Living" : "Leaved")),
                            () -> repository.employees().stream()
                                    .filter(employee -> employee.employeeId().equalsIgnoreCase(id))
                                    .findFirst()
                                    .ifPresentOrElse(
                                            employee -> result.setText("Employee: " + employee.name() + "\nRole: " + employee.role()
                                                    + "\nPhone: " + employee.phone() + "\nRoom: " + employee.roomNo()
                                                    + "\nStatus: " + (employee.active() ? "Living" : "Leaved")),
                                            () -> result.setText("No registration found for ID: " + id)
                                    )
                    );
        });

        HBox controls = new HBox(10, idField, scan);
        controls.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(idField, Priority.ALWAYS);

        VBox content = new VBox(18, title, controls, result);
        content.setPadding(new Insets(22));
        return content;
    }

    private VBox masterDetail(TableView<?> table, GridPane form) {
        VBox content = new VBox(18, form, table);
        content.setPadding(new Insets(22));
        VBox.setVgrow(table, Priority.ALWAYS);
        return content;
    }

    private GridPane form(String title, javafx.scene.Node... fields) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("form-panel");
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        grid.add(label, 0, 0, 4, 1);

        for (int i = 0; i < fields.length; i++) {
            grid.add(fields[i], i % 4, 1 + i / 4);
            GridPane.setHgrow(fields[i], Priority.ALWAYS);
        }
        return grid;
    }

    private TextField field(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }

    private <T> TableColumn<T, String> column(String title, java.util.function.Function<T, String> mapper) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(mapper.apply(data.getValue())));
        return column;
    }

    private TableColumn<String[], String> textArrayColumn(String title, int index) {
        TableColumn<String[], String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[index]));
        return column;
    }

    private void refreshAll() {
        studentRows.setAll(repository.students());
        employeeRows.setAll(repository.employees());
        roomRows.setAll(repository.rooms());
        paymentRows.setAll(repository.payments());
        stats.setText("Students: " + repository.students().size()
                + "   Employees: " + repository.employees().size()
                + "   Rooms: " + repository.rooms().size()
                + "   Payments: " + repository.payments().size());
        livingStudentsValue.setText(String.valueOf(repository.students().stream().filter(Student::active).count()));
        leavedStudentsValue.setText(String.valueOf(repository.students().stream().filter(Predicate.not(Student::active)).count()));
        livingEmployeesValue.setText(String.valueOf(repository.employees().stream().filter(Employee::active).count()));
        paymentValue.setText(String.valueOf(repository.payments().size()));
    }

    private void clear(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException ex) {
            return 0;
        }
    }

}
