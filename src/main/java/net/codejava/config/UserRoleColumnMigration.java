package net.codejava.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(0)
public class UserRoleColumnMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public UserRoleColumnMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        String columnType = jdbcTemplate.query(
                """
                SELECT COLUMN_TYPE
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = 'users'
                  AND COLUMN_NAME = 'role'
                """,
                rs -> rs.next() ? rs.getString("COLUMN_TYPE") : null
        );

        if (columnType != null && columnType.startsWith("enum(")) {
            jdbcTemplate.execute("ALTER TABLE users MODIFY COLUMN role VARCHAR(20) NOT NULL");
        }
    }
}
