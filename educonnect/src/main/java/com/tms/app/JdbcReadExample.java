package com.tms.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcReadExample {
    public static void main(String[] args) throws SQLException {
        String url = System.getenv().getOrDefault(
                "TMS_JDBC_URL", "jdbc:mysql://127.0.0.1:3306/tms_db");
        String user = System.getenv("TMS_DB_USER");
        String password = System.getenv("TMS_DB_PASSWORD");
        if (user == null || password == null) {
            throw new IllegalStateException("TMS database settings are missing");
        }

        String sql = "SELECT StudentID, FirstName, LastName FROM Students WHERE StudentID = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, 1);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    System.out.println(rows.getInt("StudentID") + " | "
                            + rows.getString("FirstName") + " " + rows.getString("LastName"));
                } else {
                    System.out.println("student not found");
                }
            }
        }
    }
}
