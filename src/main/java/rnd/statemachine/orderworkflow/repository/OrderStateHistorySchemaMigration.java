package rnd.statemachine.orderworkflow.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OrderStateHistorySchemaMigration implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            migratePrimaryKeyIfNeeded(connection);
            return null;
        });
    }

    private void migratePrimaryKeyIfNeeded(Connection connection) throws SQLException {
        List<String> primaryKeyColumns = new ArrayList<>();
        String primaryKeyName = null;
        try (ResultSet keys = connection.getMetaData().getPrimaryKeys(
                connection.getCatalog(), null, "ORDER_STATE")) {
            while (keys.next()) {
                primaryKeyColumns.add(keys.getString("COLUMN_NAME"));
                primaryKeyName = keys.getString("PK_NAME");
            }
        }

        if (primaryKeyColumns.equals(List.of("ID"))) {
            return;
        }
        if (!primaryKeyColumns.equals(List.of("ORDER_ID")) || primaryKeyName == null) {
            throw new IllegalStateException("Unexpected primary key for order_state: " + primaryKeyColumns);
        }

        // Hibernate's schema update adds the identity column but does not replace the old primary key.
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE order_state DROP CONSTRAINT \"" +
                    primaryKeyName.replace("\"", "\"\"") + "\"");
            statement.execute("ALTER TABLE order_state ADD PRIMARY KEY (id)");
        }
    }
}
