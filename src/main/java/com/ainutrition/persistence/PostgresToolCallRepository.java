package com.ainutrition.persistence;

import com.ainutrition.domain.ToolCallEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PostgresToolCallRepository {

    private final Connection connection;

    public PostgresToolCallRepository(Connection connection) {
        this.connection = connection;
    }

    public void save(ToolCallEvent event) {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO tool_calls(request_id, tool_name, latency_ms, status, created_at) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, event.requestId());
            ps.setString(2, event.toolName());
            ps.setLong(3, event.latencyMs());
            ps.setString(4, event.status());
            ps.setObject(5, event.createdAt());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to save tool call", e);
        }
    }
}
