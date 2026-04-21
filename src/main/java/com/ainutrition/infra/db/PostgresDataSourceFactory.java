package com.ainutrition.infra.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class PostgresDataSourceFactory {

    private PostgresDataSourceFactory() {
    }

    public static Connection open() throws SQLException {
        String url = System.getenv().getOrDefault("PG_URL", "jdbc:postgresql://localhost:5432/nutrition");
        String user = System.getenv().getOrDefault("PG_USER", "nutrition");
        String pass = System.getenv().getOrDefault("PG_PASSWORD", "nutrition");
        return DriverManager.getConnection(url, user, pass);
    }
}
