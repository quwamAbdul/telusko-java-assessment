package assessment;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// this is class responsible for managing database connections.
public final class ConnectionConfig {

    private static final Dotenv dotenv = Dotenv.configure().load();

    private static final String HOST = dotenv.get("DB_HOST");
    private static final String USER = dotenv.get("DB_USERNAME");
    private static final String PASSWORD = dotenv.get("DB_PASSWORD");

    public static Connection getConnection() {

        try {
            return DriverManager.getConnection(HOST, USER, PASSWORD);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Unable to connect to database: " + e.getMessage(), e
            );
        }
    }
}