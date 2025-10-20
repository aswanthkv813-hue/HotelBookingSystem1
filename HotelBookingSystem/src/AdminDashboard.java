import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDashboard extends Application {

    private TableView<Booking> bookingTable;
    private TableView<Employee> employeeTable;

    @Override
    public void start(Stage stage) {

        TabPane tabPane = new TabPane();

        // ---- Bookings Tab ----
        Tab bookingsTab = new Tab("Bookings");
        bookingsTab.setClosable(false);
        bookingsTab.setContent(createBookingTab());
        tabPane.getTabs().add(bookingsTab);

        // ---- Employees Tab ----
        Tab employeesTab = new Tab("Employees");
        employeesTab.setClosable(false);
        employeesTab.setContent(createEmployeeTab());
        tabPane.getTabs().add(employeesTab);

        Scene scene = new Scene(tabPane, 800, 500);
        stage.setScene(scene);
        stage.setTitle("Admin Dashboard");
        stage.show();
    }

    // ---------------- Bookings Tab ----------------
    private VBox createBookingTab() {
        bookingTable = new TableView<>();
        bookingTable.setEditable(false);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Booking, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<Booking, String> roomCol = new TableColumn<>("Room Number");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Booking, String> checkinCol = new TableColumn<>("Check-in Date");
        checkinCol.setCellValueFactory(new PropertyValueFactory<>("checkinDate"));

        TableColumn<Booking, String> checkoutCol = new TableColumn<>("Check-out Date");
        checkoutCol.setCellValueFactory(new PropertyValueFactory<>("checkoutDate"));

        TableColumn<Booking, String> lateCol = new TableColumn<>("Late Checkout");
        lateCol.setCellValueFactory(new PropertyValueFactory<>("lateCheckoutStatus"));

        bookingTable.getColumns().addAll(idCol, userCol, roomCol, checkinCol, checkoutCol, lateCol);

        bookingTable.setItems(loadBookings());

        VBox vbox = new VBox(10, bookingTable);
        vbox.setPadding(new Insets(10));
        return vbox;
    }

    private ObservableList<Booking> loadBookings() {
        ObservableList<Booking> bookings = FXCollections.observableArrayList();
        String sql = "SELECT * FROM bookings";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int late = rs.getInt("late_checkout");
                String lateStatus = late == 1 ? "Yes" : "No";
                bookings.add(new Booking(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("room_number"),
                        rs.getDate("checkin_date").toString(),
                        rs.getDate("checkout_date").toString(),
                        lateStatus
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // ---------------- Employees Tab ----------------
    private VBox createEmployeeTab() {

        employeeTable = new TableView<>();
        employeeTable.setEditable(false);

        TableColumn<Employee, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Employee, String> positionCol = new TableColumn<>("Position");
        positionCol.setCellValueFactory(new PropertyValueFactory<>("position"));

        TableColumn<Employee, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Employee, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        employeeTable.getColumns().addAll(idCol, nameCol, positionCol, emailCol, phoneCol);

        employeeTable.setItems(loadEmployees());

        // Form to add employee
        GridPane form = new GridPane();
        form.setPadding(new Insets(10));
        form.setHgap(10);
        form.setVgap(10);

        TextField nameField = new TextField();
        TextField positionField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        Button addBtn = new Button("Add Employee");
        Label message = new Label();

        form.add(new Label("Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Position:"), 0, 1);
        form.add(positionField, 1, 1);
        form.add(new Label("Email:"), 0, 2);
        form.add(emailField, 1, 2);
        form.add(new Label("Phone:"), 0, 3);
        form.add(phoneField, 1, 3);
        form.add(addBtn, 1, 4);
        form.add(message, 1, 5);

        addBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String position = positionField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty() || position.isEmpty()) {
                message.setText("Name and Position are required!");
                message.setStyle("-fx-text-fill: red;");
                return;
            }

            if (addEmployee(name, position, email, phone)) {
                message.setText("Employee added successfully!");
                message.setStyle("-fx-text-fill: green;");
                employeeTable.setItems(loadEmployees());
                nameField.clear();
                positionField.clear();
                emailField.clear();
                phoneField.clear();
            } else {
                message.setText("Failed to add employee.");
                message.setStyle("-fx-text-fill: red;");
            }
        });

        VBox vbox = new VBox(10, employeeTable, form);
        vbox.setPadding(new Insets(10));
        return vbox;
    }

    private ObservableList<Employee> loadEmployees() {
        ObservableList<Employee> employees = FXCollections.observableArrayList();
        String sql = "SELECT * FROM employees";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(new Employee(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("position"),
                        rs.getString("email"),
                        rs.getString("phone")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return employees;
    }

    private boolean addEmployee(String name, String position, String email, String phone) {
        String sql = "INSERT INTO employees (name, position, email, phone) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, position);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        launch();
    }
}
