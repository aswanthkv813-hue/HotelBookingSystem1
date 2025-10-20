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

public class UserBookingPage extends Application {

    @Override
    public void start(Stage stage) {
        Label title = new Label("Book Your Room");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label roomLabel = new Label("Room Number:");
        TextField roomField = new TextField();

        Label checkinLabel = new Label("Check-in Date (YYYY-MM-DD):");
        TextField checkinField = new TextField();

        Label checkoutLabel = new Label("Check-out Date (YYYY-MM-DD):");
        TextField checkoutField = new TextField();

        Label lateCheckoutLabel = new Label("Late Checkout:");
        CheckBox lateCheckoutBox = new CheckBox("Yes");

        Button bookBtn = new Button("Book Room");
        Label message = new Label();

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        grid.add(roomLabel, 0, 0);
        grid.add(roomField, 1, 0);
        grid.add(checkinLabel, 0, 1);
        grid.add(checkinField, 1, 1);
        grid.add(checkoutLabel, 0, 2);
        grid.add(checkoutField, 1, 2);
        grid.add(lateCheckoutLabel, 0, 3);
        grid.add(lateCheckoutBox, 1, 3);
        grid.add(bookBtn, 1, 4);
        grid.add(message, 1, 5);

        VBox root = new VBox(15, title, grid);
        root.setAlignment(Pos.CENTER);

        bookBtn.setOnAction(e -> {
            String username = LoginPage.loggedInUser; // From login page
            String roomNumber = roomField.getText().trim();
            String checkinDate = checkinField.getText().trim();
            String checkoutDate = checkoutField.getText().trim();
            int lateCheckoutValue = lateCheckoutBox.isSelected() ? 1 : 0; // 1 = Yes, 0 = No

            if (username == null || roomNumber.isEmpty() || checkinDate.isEmpty() || checkoutDate.isEmpty()) {
                message.setText("Please fill all fields.");
                message.setStyle("-fx-text-fill: red;");
                return;
            }

            if (saveBooking(username, roomNumber, checkinDate, checkoutDate, lateCheckoutValue)) {
                message.setText("Room booked successfully!");
                message.setStyle("-fx-text-fill: green;");
            } else {
                message.setText("Failed to book room.");
                message.setStyle("-fx-text-fill: red;");
            }
        });

        Scene scene = new Scene(root, 450, 300);
        stage.setScene(scene);
        stage.setTitle("User Booking Page");
        stage.show();
    }

    private boolean saveBooking(String username, String roomNumber, String checkin, String checkout, int lateCheckout) {
        String sql = "INSERT INTO bookings (username, room_number, checkin_date, checkout_date, late_checkout) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, roomNumber);
            ps.setString(3, checkin);
            ps.setString(4, checkout);
            ps.setInt(5, lateCheckout); // store 0/1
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
