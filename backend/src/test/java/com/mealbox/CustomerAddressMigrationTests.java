package com.mealbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CustomerAddressMigrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Flyway flyway;

	@Test
	void migrationMatchesTheApprovedCustomerAndAddressSchema() throws SQLException {
		flyway.validate();
		assertTrue(Arrays.stream(flyway.info().applied())
				.anyMatch(migration -> "1".equals(migration.getVersion().getVersion())));

		try (Connection connection = dataSource.getConnection()) {
			assertEquals(expectedColumns(), columns(connection));
			assertEquals(expectedConstraints(), constraints(connection));
		}
	}

	private Map<String, ColumnDefinition> columns(Connection connection) throws SQLException {
		Map<String, ColumnDefinition> columns = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT table_name, column_name, data_type, is_nullable, column_default
						FROM information_schema.columns
						WHERE table_schema = current_schema()
						  AND table_name IN ('customers', 'customer_addresses')
						""")) {
			while (resultSet.next()) {
				String key = resultSet.getString("table_name") + "." + resultSet.getString("column_name");
				columns.put(key, new ColumnDefinition(
						resultSet.getString("data_type"),
						resultSet.getString("is_nullable"),
						resultSet.getString("column_default")));
			}
		}
		return columns;
	}

	private Set<String> constraints(Connection connection) throws SQLException {
		Set<String> constraints = new HashSet<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT conrelid::regclass::text AS table_name, pg_get_constraintdef(oid) AS definition
						FROM pg_constraint
						WHERE connamespace = current_schema()::regnamespace
						  AND conrelid IN ('customers'::regclass, 'customer_addresses'::regclass)
						  AND contype IN ('p', 'u', 'f')
						""")) {
			while (resultSet.next()) {
				constraints.add(resultSet.getString("table_name") + ":" + resultSet.getString("definition"));
			}
		}
		return constraints;
	}

	private Map<String, ColumnDefinition> expectedColumns() {
		return Map.ofEntries(
				Map.entry("customers.id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("customers.phone", new ColumnDefinition("text", "NO", null)),
				Map.entry("customers.display_name", new ColumnDefinition("text", "NO", null)),
				Map.entry("customers.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")),
				Map.entry("customers.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")),
				Map.entry("customer_addresses.id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("customer_addresses.customer_id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("customer_addresses.label", new ColumnDefinition("text", "YES", null)),
				Map.entry("customer_addresses.recipient_name", new ColumnDefinition("text", "NO", null)),
				Map.entry("customer_addresses.phone", new ColumnDefinition("text", "NO", null)),
				Map.entry("customer_addresses.address_line1", new ColumnDefinition("text", "NO", null)),
				Map.entry("customer_addresses.address_line2", new ColumnDefinition("text", "YES", null)),
				Map.entry("customer_addresses.locality", new ColumnDefinition("text", "YES", null)),
				Map.entry("customer_addresses.city", new ColumnDefinition("text", "NO", null)),
				Map.entry("customer_addresses.state", new ColumnDefinition("text", "NO", null)),
				Map.entry("customer_addresses.postal_code", new ColumnDefinition("text", "NO", null)),
				Map.entry("customer_addresses.delivery_instructions", new ColumnDefinition("text", "YES", null)),
				Map.entry("customer_addresses.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")),
				Map.entry("customer_addresses.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")));
	}

	private Set<String> expectedConstraints() {
		return Set.of(
				"customers:PRIMARY KEY (id)",
				"customers:UNIQUE (phone)",
				"customer_addresses:PRIMARY KEY (id)",
				"customer_addresses:FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT");
	}

	private record ColumnDefinition(String dataType, String nullable, String defaultValue) {
	}
}
