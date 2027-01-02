package com.tms.dao;

import com.tms.exception.DataAccessException;
import com.tms.model.Learner;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class JdbcEduConnectRepository implements IEduConnectRepository {
    private final DataSource source;

    public JdbcEduConnectRepository(DataSource source) {
        this.source = Objects.requireNonNull(source);
    }

    private static List<String> checkedColumns(EntityTable table, Map<String, Object> values) {
        Objects.requireNonNull(table);
        Objects.requireNonNull(values);
        List<String> columns = new ArrayList<>();
        for (String column : table.columns()) {
            if (values.containsKey(column)) columns.add(column);
        }
        if (columns.isEmpty() || columns.size() != values.size()) {
            throw new IllegalArgumentException("expected known non-ID columns for " + table.sqlName());
        }
        return columns;
    }

    private static void bind(PreparedStatement statement, List<String> columns,
                             Map<String, Object> values) throws SQLException {
        for (int i = 0; i < columns.size(); i++) {
            statement.setObject(i + 1, values.get(columns.get(i)));
        }
    }

    private static Map<String, Object> row(ResultSet result) throws SQLException {
        ResultSetMetaData meta = result.getMetaData();
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            row.put(meta.getColumnLabel(i), result.getObject(i));
        }
        return row;
    }

    @Override
    public int create(EntityTable table, Map<String, Object> values) {
        List<String> columns = checkedColumns(table, values);
        String sql = "INSERT INTO " + table.sqlName() + " (" + String.join(",", columns)
                + ") VALUES (" + columns.stream().map(c -> "?").collect(Collectors.joining(",")) + ")";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, columns, values);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("insert returned no key");
                return keys.getInt(1);
            }
        } catch (SQLException cause) {
            throw new DataAccessException("create " + table.sqlName(), cause);
        }
    }

    @Override
    public Optional<Map<String, Object>> find(EntityTable table, int id) {
        Objects.requireNonNull(table);
        String sql = "SELECT * FROM " + table.sqlName() + " WHERE " + table.idColumn() + " = ?";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? Optional.of(row(results)) : Optional.empty();
            }
        } catch (SQLException cause) {
            throw new DataAccessException("find " + table.sqlName(), cause);
        }
    }

    @Override
    public List<Map<String, Object>> findAll(EntityTable table) {
        Objects.requireNonNull(table);
        String sql = "SELECT * FROM " + table.sqlName() + " ORDER BY " + table.idColumn();
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            List<Map<String, Object>> rows = new ArrayList<>();
            while (results.next()) rows.add(row(results));
            return rows;
        } catch (SQLException cause) {
            throw new DataAccessException("list " + table.sqlName(), cause);
        }
    }

    @Override
    public boolean update(EntityTable table, int id, Map<String, Object> values) {
        List<String> columns = checkedColumns(table, values);
        String set = columns.stream().map(c -> c + " = ?").collect(Collectors.joining(","));
        String sql = "UPDATE " + table.sqlName() + " SET " + set + " WHERE " + table.idColumn() + " = ?";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, columns, values);
            statement.setInt(columns.size() + 1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException cause) {
            throw new DataAccessException("update " + table.sqlName(), cause);
        }
    }

    @Override
    public boolean delete(EntityTable table, int id) {
        Objects.requireNonNull(table);
        String sql = "DELETE FROM " + table.sqlName() + " WHERE " + table.idColumn() + " = ?";
        try (Connection connection = source.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException cause) {
            throw new DataAccessException("delete " + table.sqlName(), cause);
        }
    }

    @Override
    public Optional<Learner> findLearnerById(int id) {
        return find(EntityTable.STUDENTS, id).map(r -> new Learner(
                ((Number) r.get("StudentID")).intValue(),
                (String) r.get("FirstName"), (String) r.get("LastName"),
                (String) r.get("Email")));
    }
}
