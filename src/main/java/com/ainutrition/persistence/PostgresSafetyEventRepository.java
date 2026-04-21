package com.ainutrition.persistence;

import com.ainutrition.domain.SafetyEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PostgresSafetyEventRepository {

    private final Connection connection;

    public PostgresSafetyEventRepository(Connection connection) {
        this.connection = connection;
    }

    public void save(SafetyEvent event) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO safety_events(request_id, user_id, flags, blocked, created_at) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, event.requestId());
            ps.setString(2, event.userId());
            ps.setString(3, String.join(",", event.flags()));
            ps.setBoolean(4, event.blocked());
            ps.setObject(5, event.createdAt());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save safety event", e);
        }
    }
}
