package io.hexlet;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UserDAO {
    private Connection conn;

    public UserDAO(Connection conn) {
        this.conn = conn;
    }

    public void save(User user) throws SQLException {
        if (user.getId() == null) {
            var sql = "INSERT INTO users (username, phone) VALUES (?, ?)";
            try (var stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPhone());
                stmt.executeUpdate();

                var keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                } else {
                    throw new SQLException("ID не был возвращен после сохранения объекта в таблицу");
                }

            }
        } else {
            var sql = "UPDATE users SET username = ?, phone = ? WHERE id = ?";

            try (var stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getPhone());
                stmt.setLong(3, user.getId());
                stmt.executeUpdate();
            }
        }
    }

    public Optional<User> find(Long id) throws SQLException {
        var sql = "SELECT * FROM users WHERE id = ?";
        try (var stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            var result = stmt.executeQuery();
            if (result.next()) {
                var username = result.getString("username");
                var phone = result.getString("phone");
                var user = new User(username, phone);
                user.setId(id);
                return Optional.of(user);
            }
            return Optional.empty();
        }
    }

    public void delete(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("id не может быть равен null");
        }
        var sql = "DELETE FROM users WHERE id = ?";
        try (var stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }
}
