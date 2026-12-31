package com.mealbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
class CoreIntegrityMigrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Flyway flyway;

	@Test
	void validatesCoreMigrationsAndIsIdempotent() {
		flyway.validate();
		assertEquals(Set.of("1", "2", "3", "4", "5"), Arrays.stream(flyway.info().applied())
				.map(migration -> migration.getVersion().getVersion())
				.collect(Collectors.toSet()));
		assertEquals(0, flyway.migrate().migrationsExecuted);
	}

	@Test
	void coreForeignKeysUniquenessAndDeleteActionsArePresent() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			Map<String, String> definitions = constraintDefinitions(connection);
			assertEquals("FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT",
					definitions.get("fk_customer_addresses_customer"));
			assertEquals("FOREIGN KEY (category_id) REFERENCES product_categories(id) ON DELETE RESTRICT",
					definitions.get("fk_products_category"));
			assertEquals("FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT",
					definitions.get("fk_product_variants_product"));
			assertEquals("FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT",
					definitions.get("fk_carts_customer"));
			assertEquals("FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE",
					definitions.get("fk_cart_items_cart"));
			assertEquals("FOREIGN KEY (product_variant_id) REFERENCES product_variants(id) ON DELETE RESTRICT",
					definitions.get("fk_cart_items_product_variant"));
			assertEquals("FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT",
					definitions.get("fk_orders_customer"));
			assertEquals("FOREIGN KEY (customer_address_id) REFERENCES customer_addresses(id) ON DELETE SET NULL",
					definitions.get("fk_orders_customer_address"));
			assertEquals("FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT",
					definitions.get("fk_order_items_order"));
			assertEquals("FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL",
					definitions.get("fk_order_items_product"));
			assertEquals("FOREIGN KEY (product_variant_id) REFERENCES product_variants(id) ON DELETE SET NULL",
					definitions.get("fk_order_items_product_variant"));
			assertFalse(definitions.containsKey("fk_orders_subscription_occurrence"));

			Set<String> uniqueConstraints = uniqueConstraintNames(connection);
			assertTrue(uniqueConstraints.containsAll(Set.of(
					"uq_customers_phone",
					"uq_product_categories_name",
					"uq_product_categories_slug",
					"uq_product_variants_product_label",
					"uq_carts_customer",
					"uq_cart_items_cart_variant",
					"uq_orders_checkout_idempotency_key")));
		}
	}

	@Test
	void requiredBaseIndexesArePresentWithoutRedundantCartIndex() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			Map<String, String> indexes = indexDefinitions(connection);
			assertTrue(indexes.get("idx_customer_addresses_customer").contains("(customer_id)"));
			assertTrue(indexes.get("idx_products_category_available").contains("(category_id, is_available)"));
			assertTrue(indexes.get("idx_product_variants_product_available").contains("(product_id, is_available)"));
			assertTrue(indexes.get("idx_orders_customer_created").contains("(customer_id, created_at DESC)"));
			assertTrue(indexes.get("idx_orders_status_created").contains("(status, created_at)"));
			assertFalse(indexes.containsKey("idx_cart_items_cart"));
		}
	}

	@Test
	void duplicateCoreValuesAndInvalidAddressReferencesAreRejected() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			UUID customerId = UUID.randomUUID();
			String phone = "+91" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
			insertCustomer(connection, customerId, phone);
			UUID productId = UUID.randomUUID();
			try {
				assertSqlState("23505", () -> insertCustomer(connection, UUID.randomUUID(), phone));
				assertSqlState("23503", () -> insertAddressForUnknownCustomer(connection));

				insertRecipeProduct(connection, productId);
				insertVariant(connection, productId, "Same label");
				assertSqlState("23505", () -> insertVariant(connection, productId, "Same label"));
			} finally {
				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM product_variants WHERE product_id = ?")) {
					statement.setObject(1, productId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM products WHERE id = ?")) {
					statement.setObject(1, productId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM customers WHERE id = ?")) {
					statement.setObject(1, customerId);
					statement.executeUpdate();
				}
			}
		}
	}

	private Map<String, String> constraintDefinitions(Connection connection) throws SQLException {
		Map<String, String> definitions = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT conname, pg_get_constraintdef(oid) AS definition
						FROM pg_constraint
						WHERE connamespace = current_schema()::regnamespace
						  AND contype = 'f'
						""")) {
			while (resultSet.next()) {
				definitions.put(resultSet.getString("conname"), resultSet.getString("definition"));
			}
		}
		return definitions;
	}

	private Set<String> uniqueConstraintNames(Connection connection) throws SQLException {
		Set<String> names = new HashSet<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT conname
						FROM pg_constraint
						WHERE connamespace = current_schema()::regnamespace
						  AND contype = 'u'
						""")) {
			while (resultSet.next()) {
				names.add(resultSet.getString("conname"));
			}
		}
		return names;
	}

	private Map<String, String> indexDefinitions(Connection connection) throws SQLException {
		Map<String, String> definitions = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT indexname, indexdef
						FROM pg_indexes
						WHERE schemaname = current_schema()
						""")) {
			while (resultSet.next()) {
				definitions.put(resultSet.getString("indexname"), resultSet.getString("indexdef"));
			}
		}
		return definitions;
	}

	private void insertCustomer(Connection connection, UUID id, String phone) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO customers (id, phone, display_name)
				VALUES (?, ?, 'Core integrity migration test')
				""")) {
			statement.setObject(1, id);
			statement.setString(2, phone);
			statement.executeUpdate();
		}
	}

	private void insertAddressForUnknownCustomer(Connection connection) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO customer_addresses (
				    id, customer_id, recipient_name, phone, address_line1, city, state, postal_code
				)
				VALUES (?, ?, 'Test recipient', '+911234567890', 'Test address', 'Delhi', 'Delhi', '110001')
				""")) {
			statement.setObject(1, UUID.randomUUID());
			statement.setObject(2, UUID.randomUUID());
			statement.executeUpdate();
		}
	}

	private void insertRecipeProduct(Connection connection, UUID productId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO products (id, category_id, name, description)
				SELECT ?, id, 'Core integrity test product', 'Test description'
				FROM product_categories
				WHERE name = 'RECIPE_KIT'
				""")) {
			statement.setObject(1, productId);
			assertEquals(1, statement.executeUpdate());
		}
	}

	private void insertVariant(Connection connection, UUID productId, String label) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO product_variants (id, product_id, variant_label, unit_price)
				VALUES (?, ?, ?, 1.00)
				""")) {
			statement.setObject(1, UUID.randomUUID());
			statement.setObject(2, productId);
			statement.setString(3, label);
			statement.executeUpdate();
		}
	}

	private void assertSqlState(String expectedState, SqlOperation operation) {
		SQLException exception = assertThrows(SQLException.class, operation::run);
		assertEquals(expectedState, exception.getSQLState());
	}

	@FunctionalInterface
	private interface SqlOperation {
		void run() throws SQLException;
	}
}
