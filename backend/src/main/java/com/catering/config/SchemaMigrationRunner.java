package com.catering.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SchemaMigrationRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SchemaMigrationRunner.class);

    private final DataSource dataSource;

    public SchemaMigrationRunner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Keep migrations tiny and additive to avoid surprising data loss.
        ensureUsersStoreIdColumn();
    }

    private void ensureUsersStoreIdColumn() {
        try (Connection connection = dataSource.getConnection()) {
            int count = 0;
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT COUNT(1) FROM information_schema.COLUMNS "
                            + "WHERE TABLE_SCHEMA = DATABASE() "
                            + "AND TABLE_NAME = 'users' "
                            + "AND COLUMN_NAME = 'store_id'")) {
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        count = resultSet.getInt(1);
                    }
                }
            }

            if (count > 0) {
                return;
            }

            log.info("Schema migration: adding users.store_id column");
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "ALTER TABLE users ADD COLUMN store_id BIGINT NOT NULL DEFAULT 1001 AFTER role");
            }
        } catch (Exception ex) {
            // Don't block startup; the feature will fail loudly and the logs help debugging.
            log.warn("Schema migration: failed to ensure users.store_id column", ex);
        }
    }
}

