package com.tms.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Types;

public final class JdbcEnrollmentCall {
    private final String url;
    private final String user;
    private final String password;

    public JdbcEnrollmentCall(String url, String user, String password) {
        if (url == null || user == null || password == null) {
            throw new IllegalArgumentException("database settings are missing");
        }
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public int enroll(int studentId, int batchId) throws SQLException {
        if (studentId <= 0 || batchId <= 0) {
            throw new IllegalArgumentException("studentId and batchId must be positive");
        }
        try (Connection connection = DriverManager.getConnection(url, user, password);
             CallableStatement call = connection.prepareCall("{call sp_enroll_learner(?, ?, ?)}")) {
            call.setInt(1, studentId);
            call.setInt(2, batchId);
            call.registerOutParameter(3, Types.INTEGER);
            call.execute();
            return call.getInt(3);
        }
    }
}
