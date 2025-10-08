package src;

import java.sql.*;

public class DBHelper {
    // Read connection settings from environment variables with sensible defaults
    private static final String MYSQL_HOST = System.getenv().getOrDefault("MYSQL_HOST", "localhost");
    private static final String MYSQL_PORT = System.getenv().getOrDefault("MYSQL_PORT", "3306");
    private static final String MYSQL_DB = System.getenv().getOrDefault("MYSQL_DB", "cookbook");
    private static final String MYSQL_USER = System.getenv().getOrDefault("MYSQL_USER", "root");
    private static final String MYSQL_PASS = System.getenv().getOrDefault("MYSQL_PASS", "");

    private static final String DB_URL = String.format("jdbc:mysql://%s:%s/%s?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true",
            MYSQL_HOST, MYSQL_PORT, MYSQL_DB);

    public static void init() throws SQLException {
        try (Connection conn = connect(); Statement st = conn.createStatement()) {
            // Ensure InnoDB engine to support foreign keys
            // users table
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
                            "username VARCHAR(255) UNIQUE NOT NULL, " +
                            "pwd_hash BLOB NOT NULL, " +
                            "salt BLOB NOT NULL" +
                            ") ENGINE=InnoDB;"
            );

            // recipes table
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS recipes (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
                            "user_id INT NOT NULL, " +
                            "title VARCHAR(255) NOT NULL, " +
                            "category VARCHAR(255), " +
                            "ingredients TEXT, " +
                            "steps TEXT, " +
                            "tags VARCHAR(255), " +
                            "UNIQUE (user_id, title), " +
                            "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                            ") ENGINE=InnoDB;"
            );

            // favorites table
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS favorites (" +
                            "user_id INT NOT NULL, " +
                            "recipe_id INT NOT NULL, " +
                            "PRIMARY KEY (user_id, recipe_id), " +
                            "FOREIGN KEY (user_id) REFERENCES users(id), " +
                            "FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE" +
                            ") ENGINE=InnoDB;"
            );
        }
    }

    public static Connection connect() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            String msg = "MySQL JDBC driver not found on classpath.\n" +
                    "Add the MySQL Connector/J JAR (e.g. mysql-connector-j-<version>.jar) to the classpath.\n\n" +
                    "Example (bash):\n" +
                    "  java -cp out:mysql-connector-j-9.4.0.jar src.Main\n\n" +
                    "Also configure connection via environment variables: MYSQL_HOST, MYSQL_PORT, MYSQL_DB, MYSQL_USER, MYSQL_PASS.";
            // Print to stderr with instructions
            System.err.println(msg);
            throw new SQLException("MySQL JDBC driver not found on classpath. See stderr for instructions.", e);
        }

        // Build connection and connect using user/password
        return DriverManager.getConnection(DB_URL, MYSQL_USER, MYSQL_PASS);
    }

}
