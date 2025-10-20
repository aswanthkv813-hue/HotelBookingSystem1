import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hotel_db"; // database name
    private static final String USER = "root";         // your MySQL username
    private static final String PASSWORD = "Admin@123"; // your actual MySQL password

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
