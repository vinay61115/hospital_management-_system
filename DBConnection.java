
package jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/hospital_db?useSSL=false";

    private static final String USER = "root";

    // Password environment variable se aayega
    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");
    
    public static Connection getConnection() throws SQLException {
        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException("DB_PASSWORD environment variable set nahi hai.");
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
