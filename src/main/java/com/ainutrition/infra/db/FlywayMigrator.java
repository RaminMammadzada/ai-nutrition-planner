package com.ainutrition.infra.db;

import org.flywaydb.core.Flyway;

public final class FlywayMigrator {

    private FlywayMigrator() {
    }

    public static void migrate() {
        String url = System.getenv().getOrDefault("PG_URL", "jdbc:postgresql://localhost:5432/nutrition");
        String user = System.getenv().getOrDefault("PG_USER", "nutrition");
        String pass = System.getenv().getOrDefault("PG_PASSWORD", "nutrition");

        Flyway.configure()
                .dataSource(url, user, pass)
                .locations("classpath:db/migration")
                .load()
                .migrate();
    }
}
