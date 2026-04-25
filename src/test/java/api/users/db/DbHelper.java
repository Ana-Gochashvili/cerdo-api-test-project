package api.users.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class DbHelper {

    private static final Logger log = LoggerFactory.getLogger(DbHelper.class);
    private static final String URL = "jdbc:sqlite:test_results.db";

    public static void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS test_results ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "test_name TEXT, "
                + "status TEXT, "
                + "execution_time DATETIME)";
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            log.error("Could not create table: {}", e.getMessage());
        }
    }

    public static void saveResult(String testName, String status) {
        String exists = "SELECT id FROM test_results WHERE test_name = ?";
        String update = "UPDATE test_results SET status = ?, execution_time = ? WHERE test_name = ?";
        String insert = "INSERT INTO test_results (test_name, status, execution_time) VALUES (?, ?, ?)";

        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = c.prepareStatement(exists)) {

            ps.setString(1, testName);
            ResultSet resultSet = ps.executeQuery();

            if (resultSet.next()) {
                try (PreparedStatement u = c.prepareStatement(update)) {
                    u.setString(1, status);
                    u.setString(2, LocalDateTime.now().toString());
                    u.setString(3, testName);
                    u.executeUpdate();
                }
            } else {
                try (PreparedStatement i = c.prepareStatement(insert)) {
                    i.setString(1, testName);
                    i.setString(2, status);
                    i.setString(3, LocalDateTime.now().toString());
                    i.executeUpdate();
                }
            }
        } catch (SQLException e) {
            log.error("Could not save test result: {}", e.getMessage());
        }
    }
}
