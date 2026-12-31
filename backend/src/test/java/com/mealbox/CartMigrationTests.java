package com.mealbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CartMigrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Flyway flyway;

	@Test
	void migrationMatchesTheDocumentedCartSchema() throws SQLException {
		flyway.validate();
		assertEquals(Set.of("1", "2", "3", "4", "5"), Arrays.stream(flyway.info().applied())
				.map(migration -> migration.getVersion().getVersion())
				.collect(Collectors.toSet()));

		try (Connection connection = dataSource.getConnection()) {
			assertEquals(expectedColumns(), columns(connection));
			assertEquals(expectedConstraintNames(), constraintNames(connection));
			Map<String, String> definitions = constraintDefinitions(connection);
			assertEquals("FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT",
					definitions.get("fk_carts_customer"));
			assertEquals("FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE",
					definitions.get("fk_cart_items_cart"));
			assertEquals("FOREIGN KEY (product_variant_id) REFERENCES product_variants(id) ON DELETE RESTRICT",
					definitions.get("fk_cart_items_product_variant"));
		}
	}

	@Test
	void enforcesOneCartPerCustomerUniqueLinesAndPositiveQuantities() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			UUID customerId = insertCustomer(connection);
			UUID cartId = insertCart(connection, customerId);
			UUID variantId = insertVariant(connection);
			try {
				assertSqlState("23505", () -> insertCart(connection, customerId));
				assertSqlState("23514", () -> insertCartItem(connection, cartId, variantId, 0));
				assertSqlState("23514", () -> insertCartItem(connection, cartId, variantId, -1));

				assertEquals(1, insertCartItem(connection, cartId, variantId, 1));
				assertSqlState("23505", () -> insertCartItem(connection, cartId, variantId, 2));
			} finally {
				deleteCart(connection, cartId);
				deleteVariant(connection, variantId);
				deleteCustomer(connection, customerId);
			}
		}
	}

	@Test
	void enforcesForeignKeysAndDocumentedDeletionBehavior() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			UUID customerId = insertCustomer(connection);
			UUID cartId = insertCart(connection, customerId);
			UUID variantId = insertVariant(connection);
			try {
				assertSqlState("23503", () -> insertCart(connection, UUID.randomUUID()));
				assertSqlState("23503", () -> insertCartItem(connection, UUID.randomUUID(), variantId, 1));
				assertSqlState("23503", () -> insertCartItem(connection, cartId, UUID.randomUUID(), 1));

				insertCartItem(connection, cartId, variantId, 1);
				assertSqlState("23001", () -> deleteCustomer(connection, customerId));
				assertSqlState("23001", () -> deleteVariant(connection, variantId));

				deleteCart(connection, cartId);
				assertEquals(0, cartItemCount(connection, cartId));
				deleteVariant(connection, variantId);
				deleteCustomer(connection, customerId);
			} finally {
				deleteCart(connection, cartId);
				deleteVariant(connection, variantId);
				deleteCustomer(connection, customerId);
			}
		}
	}

	private Map<String, ColumnDefinition> columns(Connection connection) throws SQLException {
		Map<String, ColumnDefinition> columns = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT table_name, column_name, data_type, is_nullable, column_default
						FROM information_schema.columns
						WHERE table_schema = current_schema()
						  AND table_name IN ('carts', 'cart_items')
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

	private Set<String> constraintNames(Connection connection) throws SQLException {
		Set<String> names = new HashSet<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT conname
						FROM pg_constraint
						WHERE connamespace = current_schema()::regnamespace
						  AND conrelid IN ('carts'::regclass, 'cart_items'::regclass)
						  AND contype IN ('p', 'u', 'f', 'c')
						""")) {
			while (resultSet.next()) {
				names.add(resultSet.getString("conname"));
			}
		}
		return names;
	}

	private Map<String, String> constraintDefinitions(Connection connection) throws SQLException {
		Map<String, String> definitions = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT conname, pg_get_constraintdef(oid) AS definition
						FROM pg_constraint
						WHERE connamespace = current_schema()::regnamespace
						  AND conname IN (
						      'fk_carts_customer',
						      'fk_cart_items_cart',
						      'fk_cart_items_product_variant'
						  )
						""")) {
			while (resultSet.next()) {
				definitions.put(resultSet.getString("conname"), resultSet.getString("definition"));
			}
		}
		return definitions;
	}

	private Map<String, ColumnDefinition> expectedColumns() {
		return Map.ofEntries(
				Map.entry("carts.id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("carts.customer_id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("carts.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")),
				Map.entry("carts.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")),
				Map.entry("cart_items.id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("cart_items.cart_id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("cart_items.product_variant_id", new ColumnDefinition("uuid", "NO", null)),
				Map.entry("cart_items.quantity", new ColumnDefinition("integer", "NO", null)),
				Map.entry("cart_items.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")),
				Map.entry("cart_items.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP")));
	}

	private Set<String> expectedConstraintNames() {
		return Set.of(
				"pk_carts",
				"uq_carts_customer",
				"fk_carts_customer",
				"pk_cart_items",
				"uq_cart_items_cart_variant",
				"fk_cart_items_cart",
				"fk_cart_items_product_variant",
				"ck_cart_items_quantity");
	}

	private UUID insertCustomer(Connection connection) throws SQLException {
		UUID customerId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO customers (id, phone, display_name)
				VALUES (?, ?, 'Cart migration test')
				""")) {
			statement.setObject(1, customerId);
			statement.setString(2, "+91" + UUID.randomUUID().toString().replace("-", "").substring(0, 10));
			statement.executeUpdate();
		}
		return customerId;
	}

	private UUID insertCart(Connection connection, UUID customerId) throws SQLException {
		UUID cartId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement(
				"INSERT INTO carts (id, customer_id) VALUES (?, ?)")) {
			statement.setObject(1, cartId);
			statement.setObject(2, customerId);
			statement.executeUpdate();
		}
		return cartId;
	}

	private UUID insertVariant(Connection connection) throws SQLException {
		UUID productId = UUID.randomUUID();
		UUID variantId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO products (id, category_id, name, description)
				SELECT ?, id, 'Cart migration test product', 'Test description'
				FROM product_categories
				WHERE name = 'RECIPE_KIT'
				""")) {
			statement.setObject(1, productId);
			assertEquals(1, statement.executeUpdate());
		}
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO product_variants (id, product_id, variant_label, unit_price)
				VALUES (?, ?, 'Cart migration test variant', 1.00)
				""")) {
			statement.setObject(1, variantId);
			statement.setObject(2, productId);
			statement.executeUpdate();
		}
		return variantId;
	}

	private int insertCartItem(Connection connection, UUID cartId, UUID variantId, int quantity) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO cart_items (id, cart_id, product_variant_id, quantity)
				VALUES (?, ?, ?, ?)
				""")) {
			statement.setObject(1, UUID.randomUUID());
			statement.setObject(2, cartId);
			statement.setObject(3, variantId);
			statement.setInt(4, quantity);
			return statement.executeUpdate();
		}
	}

	private void assertSqlState(String expectedState, SqlOperation operation) {
		SQLException exception = assertThrows(SQLException.class, operation::run);
		assertEquals(expectedState, exception.getSQLState());
	}

	private void deleteCart(Connection connection, UUID cartId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM carts WHERE id = ?")) {
			statement.setObject(1, cartId);
			statement.executeUpdate();
		}
	}

	private void deleteVariant(Connection connection, UUID variantId) throws SQLException {
		UUID productId;
		try (PreparedStatement statement = connection.prepareStatement(
				"SELECT product_id FROM product_variants WHERE id = ?")) {
			statement.setObject(1, variantId);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (!resultSet.next()) {
					return;
				}
				productId = resultSet.getObject("product_id", UUID.class);
			}
		}
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM product_variants WHERE id = ?")) {
			statement.setObject(1, variantId);
			statement.executeUpdate();
		}
		try (PreparedStatement statement = connection.prepareStatement("""
				DELETE FROM products WHERE id = ?
				""")) {
			statement.setObject(1, productId);
			statement.executeUpdate();
		}
	}

	private void deleteCustomer(Connection connection, UUID customerId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM customers WHERE id = ?")) {
			statement.setObject(1, customerId);
			statement.executeUpdate();
		}
	}

	private int cartItemCount(Connection connection, UUID cartId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM cart_items WHERE cart_id = ?")) {
			statement.setObject(1, cartId);
			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				return resultSet.getInt(1);
			}
		}
	}

	@FunctionalInterface
	private interface SqlOperation {
		void run() throws SQLException;
	}

	private record ColumnDefinition(String dataType, String nullable, String defaultValue) {
	}
}
