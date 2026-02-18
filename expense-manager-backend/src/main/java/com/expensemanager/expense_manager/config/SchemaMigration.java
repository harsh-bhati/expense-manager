package com.expensemanager.expense_manager.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(0)
public class SchemaMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public SchemaMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute(
                "ALTER TABLE expense ADD COLUMN IF NOT EXISTS anomaly BOOLEAN DEFAULT FALSE"
            );
        } catch (Exception ignored) {
            // Table might not exist yet (first run) - Hibernate will create it
        }
    }
}
