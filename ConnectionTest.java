
package jdbc;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionTest {

    public static void main(String[] args) {

        // Check karo Java ko environment variable mil raha hai ya nahi
        String password = System.getenv("DB_PASSWORD");

        System.out.println(
                "DB_PASSWORD found: " + (password != null)
        );

        try (Connection con = DBConnection.getConnection()) {

            System.out.println("Database Connected Successfully!");

        } catch (SQLException e) {

            System.out.println("Database connection failed:");
            System.out.println(e.getMessage());
        }
    }
}
