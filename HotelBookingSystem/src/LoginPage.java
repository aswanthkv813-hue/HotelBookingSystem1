import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginPage extends Application {

    public static String loggedInUser = null; // ✅ To remember the username across pages

    @Override
    public void start(Stage stage) {

        // --- UI Elements ---
        Label title = new Label("Hotel Management Login");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label userLabel = new Label("Username:");
        TextField userField = new TextField();
        userField.setPromptText("Enter username");

        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter password");

        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #0078D7; -fx-text-fill: white; -fx-font-weight: bold;");
        Label message = new Label();

        // --- Layout Setup ---
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);
        grid.add(userLabel, 0, 0);
        grid.add(userField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passField, 1, 1);
        grid.add(loginBtn, 1, 2);
        grid.add(message, 1, 3);

        VBox root = new VBox(15, title, grid);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        // --- Button Action ---
        loginBtn.setOnAction(e -> {
            String username = userField.getText().trim();
            String password = passField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                message.setText("Please enter both username and password!");
                message.setStyle("-fx-text-fill: red;");
                return;
            }

            String role = authenticateRole(username, password);

            if (role == null) {
                message.setText("Invalid username or password!");
                message.setStyle("-fx-text-fill: red;");
            } else {
                loggedInUser = username; // ✅ Save the logged-in username
                message.setText("Login successful!");
                message.setStyle("-fx-text-fill: green;");

                try {
                    if (role.equals("admin")) {
                        new AdminDashboard().start(new Stage());
                    } else if (role.equals("user")) {
                        new UserBookingPage().start(new Stage());
                    }
                    stage.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        Scene scene = new Scene(root, 400, 250);
        stage.setScene(scene);
        stage.setTitle("Login Page");
        stage.show();
    }

    // --- Authentication Method ---
    public static String authenticateRole(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT role FROM users WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("role"); // "admin" or "user"
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        launch();
    }
}
