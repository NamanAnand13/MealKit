package com.mealbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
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
class OrderMigrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Flyway flyway;

	@Test
	void migrationMatchesTheDocumentedOrderSchema() throws SQLException {
		flyway.validate();
		assertEquals(Set.of("1", "2", "3", "4", "5"), Arrays.stream(flyway.info().applied())
				.map(migration -> migration.getVersion().getVersion())
				.collect(Collectors.toSet()));

		try (Connection connection = dataSource.getConnection()) {
			assertEquals(expectedColumns(), columns(connection));
			assertEquals(expectedConstraintNames(), constraintNames(connection));
			Map<String, String> definitions = constraintDefinitions(connection);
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
			assertNull(definitions.get("fk_orders_subscription_occurrence"));
			assertEquals("CURRENT_TIMESTAMP", defaultValue(connection, "orders.created_at"));
			assertEquals("CURRENT_TIMESTAMP", defaultValue(connection, "orders.updated_at"));
			assertEquals("0", defaultValue(connection, "orders.tax_amount"));
			assertEquals("0", defaultValue(connection, "orders.wallet_contribution"));
			assertEquals("0", defaultValue(connection, "orders.online_amount_paid"));
			assertEquals("0", defaultValue(connection, "orders.cod_amount_due"));
			assertEquals("0", defaultValue(connection, "orders.refund_amount"));
			assertEquals("'[]'::jsonb", defaultValue(connection, "orders.refund_breakdown"));
			assertEquals("CURRENT_TIMESTAMP", defaultValue(connection, "order_items.created_at"));
			assertNull(defaultValue(connection, "orders.status"));
			assertNull(defaultValue(connection, "orders.delivery_fee"));
			assertNull(defaultValue(connection, "orders.tax_breakdown"));
			assertEquals(0, subscriptionOccurrenceForeignKeyCount(connection));
		}
	}

	@Test
	void enforcesOrderIdempotencyFundingTypeLifecycleAndAmountConstraints() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			UUID customerId = insertCustomer(connection);
			UUID firstOrderId = insertOrder(connection, customerId, "order-idempotency-key", "one_time", null,
					"PLACED", "online", new BigDecimal("10.00"), new BigDecimal("0.00"),
					new BigDecimal("10.00"), null);
			try {
				assertSqlState("23503", () -> insertOrder(connection, UUID.randomUUID(), null, "one_time",
						null, "PLACED", "online", new BigDecimal("10.00"), new BigDecimal("0.00"),
						new BigDecimal("10.00"), null));
				assertSqlState("23503", () -> insertOrder(connection, customerId, null, "one_time", null,
						"PLACED", "online", new BigDecimal("10.00"), new BigDecimal("0.00"),
						new BigDecimal("10.00"), UUID.randomUUID()));
				assertSqlState("23503", () -> insertOrderItem(connection, UUID.randomUUID(), null, null));
				assertSqlState("23505", () -> insertOrder(connection, customerId, "order-idempotency-key",
						"one_time", null, "PLACED", "online", new BigDecimal("10.00"),
						new BigDecimal("0.00"), new BigDecimal("10.00"), null));
				insertOrder(connection, customerId, null, "one_time", null, "PLACED", "wallet",
						new BigDecimal("10.00"), new BigDecimal("0.00"), new BigDecimal("10.00"), null);
				insertOrder(connection, customerId, null, "one_time", null, "PLACED", "cod",
						new BigDecimal("10.00"), new BigDecimal("0.00"), new BigDecimal("10.00"), null);

				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "other", null,
						"PLACED", "online", new BigDecimal("10.00"), new BigDecimal("0.00"),
						new BigDecimal("10.00"), null));
				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "one_time",
						UUID.randomUUID(), "PLACED", "online", new BigDecimal("10.00"),
						new BigDecimal("0.00"), new BigDecimal("10.00"), null));
				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "subscription", null,
						"PLACED", "wallet", new BigDecimal("10.00"), new BigDecimal("0.00"),
						new BigDecimal("10.00"), null));
				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "one_time", null,
						"PENDING_PAYMENT", "online", new BigDecimal("10.00"), new BigDecimal("0.00"),
						new BigDecimal("10.00"), null));
				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "one_time", null,
						"PLACED", "other", new BigDecimal("10.00"), new BigDecimal("0.00"),
						new BigDecimal("10.00"), null));
				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "one_time", null,
						"PLACED", "online", new BigDecimal("-1.00"), new BigDecimal("0.00"),
						new BigDecimal("-1.00"), null));
				assertSqlState("23514", () -> insertOrder(connection, customerId, null, "one_time", null,
						"PLACED", "online", new BigDecimal("10.00"), new BigDecimal("1.00"),
						new BigDecimal("10.00"), null));

				UUID subscriptionOrderId = insertOrder(connection, customerId, null, "subscription",
						UUID.randomUUID(), "PLACED", "wallet", new BigDecimal("10.00"),
						new BigDecimal("0.00"), new BigDecimal("10.00"), null);
				assertEquals(0, subscriptionOccurrenceForeignKeyCount(connection));
				assertNull(orderAddressId(connection, firstOrderId));
				deleteOrder(connection, subscriptionOrderId);
			} finally {
				deleteCustomerOrders(connection, customerId);
				deleteCustomer(connection, customerId);
			}
		}
	}

	@Test
	void retainsDeliveryAndItemSnapshotsWhenAddressesAndCatalogueRecordsChange() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			UUID customerId = insertCustomer(connection);
			UUID addressId = insertAddress(connection, customerId);
			UUID orderId = insertOrder(connection, customerId, null, "one_time", null, "PLACED", "split",
					new BigDecimal("25.00"), new BigDecimal("5.00"), new BigDecimal("30.00"), addressId);
			UUID productId = insertProduct(connection, "Original product");
			UUID variantId = insertVariant(connection, productId, "Original variant");
			UUID orderItemId = insertOrderItem(connection, orderId, productId, variantId);

			try {
				try (PreparedStatement statement = connection.prepareStatement("""
						UPDATE customer_addresses
						SET recipient_name = 'Changed recipient',
						    address_line1 = 'Changed address'
						WHERE id = ?
						""")) {
					statement.setObject(1, addressId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement("""
						UPDATE products SET name = 'Changed product' WHERE id = ?
						""")) {
					statement.setObject(1, productId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement("""
						UPDATE product_variants
						SET variant_label = 'Changed variant', unit_price = 99.00
						WHERE id = ?
						""")) {
					statement.setObject(1, variantId);
					statement.executeUpdate();
				}
				assertEquals("Snapshot recipient", deliverySnapshot(connection, orderId, "delivery_recipient_name"));
				assertEquals("Snapshot address", deliverySnapshot(connection, orderId, "delivery_address_line1"));
				assertEquals("Original product", itemSnapshot(connection, orderItemId, "product_name_snapshot"));
				assertEquals("RECIPE_KIT", itemSnapshot(connection, orderItemId, "product_category_snapshot"));
				assertEquals("Original variant", itemSnapshot(connection, orderItemId, "variant_label_snapshot"));
				assertEquals("2", itemSnapshot(connection, orderItemId, "servings_snapshot"));
				assertEquals("READY_TO_COOK", itemSnapshot(connection, orderItemId, "preparation_option_snapshot"));
				assertEquals("12.50", itemSnapshot(connection, orderItemId, "unit_price"));
				assertEquals("25.00", itemSnapshot(connection, orderItemId, "line_total"));

				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM customer_addresses WHERE id = ?")) {
					statement.setObject(1, addressId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM product_variants WHERE id = ?")) {
					statement.setObject(1, variantId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement(
						"DELETE FROM products WHERE id = ?")) {
					statement.setObject(1, productId);
					statement.executeUpdate();
				}

				assertNull(orderAddressId(connection, orderId));
				assertNull(orderItemReference(connection, orderItemId, "product_id"));
				assertNull(orderItemReference(connection, orderItemId, "product_variant_id"));
				assertEquals("Snapshot recipient", deliverySnapshot(connection, orderId, "delivery_recipient_name"));
				assertEquals("Snapshot address", deliverySnapshot(connection, orderId, "delivery_address_line1"));
				assertEquals("Original product", itemSnapshot(connection, orderItemId, "product_name_snapshot"));
				assertEquals("RECIPE_KIT", itemSnapshot(connection, orderItemId, "product_category_snapshot"));
				assertEquals("Original variant", itemSnapshot(connection, orderItemId, "variant_label_snapshot"));
			} finally {
				deleteOrderItems(connection, orderId);
				deleteOrder(connection, orderId);
				deleteCustomerAddresses(connection, customerId);
				deleteVariant(connection, variantId);
				deleteProduct(connection, productId);
				deleteCustomer(connection, customerId);
			}
		}
	}

	private Map<String, ColumnDefinition> columns(Connection connection) throws SQLException {
		Map<String, ColumnDefinition> columns = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT table_name, column_name, data_type, is_nullable, numeric_precision,
						       numeric_scale, character_maximum_length
						FROM information_schema.columns
						WHERE table_schema = current_schema()
						  AND table_name IN ('orders', 'order_items')
						""")) {
			while (resultSet.next()) {
				String key = resultSet.getString("table_name") + "." + resultSet.getString("column_name");
				columns.put(key, new ColumnDefinition(
						resultSet.getString("data_type"),
						resultSet.getString("is_nullable"),
						nullableInteger(resultSet, "numeric_precision"),
						nullableInteger(resultSet, "numeric_scale"),
						nullableInteger(resultSet, "character_maximum_length")));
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
						  AND conrelid IN ('orders'::regclass, 'order_items'::regclass)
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
						  AND conrelid IN ('orders'::regclass, 'order_items'::regclass)
						""")) {
			while (resultSet.next()) {
				definitions.put(resultSet.getString("conname"), resultSet.getString("definition"));
			}
		}
		return definitions;
	}

	private int subscriptionOccurrenceForeignKeyCount(Connection connection) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				SELECT COUNT(*)
				FROM pg_constraint
				WHERE connamespace = current_schema()::regnamespace
				  AND conrelid = 'orders'::regclass
				  AND contype = 'f'
				  AND pg_get_constraintdef(oid) LIKE '%subscription_occurrence_id%'
				""");
				ResultSet resultSet = statement.executeQuery()) {
			resultSet.next();
			return resultSet.getInt(1);
		}
	}

	private String defaultValue(Connection connection, String qualifiedColumn) throws SQLException {
		String[] name = qualifiedColumn.split("\\.");
		try (PreparedStatement statement = connection.prepareStatement("""
				SELECT column_default
				FROM information_schema.columns
				WHERE table_schema = current_schema()
				  AND table_name = ?
				  AND column_name = ?
				""")) {
			statement.setString(1, name[0]);
			statement.setString(2, name[1]);
			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				return resultSet.getString(1);
			}
		}
	}

	private Map<String, ColumnDefinition> expectedColumns() {
		return Map.ofEntries(
				Map.entry("orders.id", column("uuid", "NO")),
				Map.entry("orders.customer_id", column("uuid", "NO")),
				Map.entry("orders.checkout_idempotency_key", column("text", "YES")),
				Map.entry("orders.order_type", column("text", "NO")),
				Map.entry("orders.subscription_occurrence_id", column("uuid", "YES")),
				Map.entry("orders.customer_address_id", column("uuid", "YES")),
				Map.entry("orders.delivery_recipient_name", column("text", "NO")),
				Map.entry("orders.delivery_phone", column("text", "NO")),
				Map.entry("orders.delivery_address_line1", column("text", "NO")),
				Map.entry("orders.delivery_address_line2", column("text", "YES")),
				Map.entry("orders.delivery_locality", column("text", "YES")),
				Map.entry("orders.delivery_city", column("text", "NO")),
				Map.entry("orders.delivery_state", column("text", "NO")),
				Map.entry("orders.delivery_postal_code", column("text", "NO")),
				Map.entry("orders.delivery_instructions", column("text", "YES")),
				Map.entry("orders.subtotal", numeric("NO", 12, 2)),
				Map.entry("orders.tax_breakdown", column("jsonb", "NO")),
				Map.entry("orders.tax_amount", numeric("NO", 12, 2)),
				Map.entry("orders.delivery_fee", numeric("NO", 12, 2)),
				Map.entry("orders.total_amount", numeric("NO", 12, 2)),
				Map.entry("orders.wallet_contribution", numeric("NO", 12, 2)),
				Map.entry("orders.remaining_amount_due", numeric("NO", 12, 2)),
				Map.entry("orders.online_amount_paid", numeric("NO", 12, 2)),
				Map.entry("orders.cod_amount_due", numeric("NO", 12, 2)),
				Map.entry("orders.refund_amount", numeric("NO", 12, 2)),
				Map.entry("orders.refund_breakdown", column("jsonb", "NO")),
				Map.entry("orders.currency", new ColumnDefinition("character", "NO", null, null, 3)),
				Map.entry("orders.payment_method", column("text", "NO")),
				Map.entry("orders.status", column("text", "NO")),
				Map.entry("orders.created_at", column("timestamp with time zone", "NO")),
				Map.entry("orders.updated_at", column("timestamp with time zone", "NO")),
				Map.entry("order_items.id", column("uuid", "NO")),
				Map.entry("order_items.order_id", column("uuid", "NO")),
				Map.entry("order_items.product_id", column("uuid", "YES")),
				Map.entry("order_items.product_variant_id", column("uuid", "YES")),
				Map.entry("order_items.product_name_snapshot", column("text", "NO")),
				Map.entry("order_items.product_category_snapshot", column("text", "NO")),
				Map.entry("order_items.variant_label_snapshot", column("text", "NO")),
				Map.entry("order_items.included_items_snapshot", column("text", "YES")),
				Map.entry("order_items.servings_snapshot", new ColumnDefinition("smallint", "YES", 16, 0, null)),
				Map.entry("order_items.preparation_option_snapshot", column("text", "YES")),
				Map.entry("order_items.preparation_details_snapshot", column("text", "YES")),
				Map.entry("order_items.quantity", new ColumnDefinition("integer", "NO", 32, 0, null)),
				Map.entry("order_items.unit_price", numeric("NO", 12, 2)),
				Map.entry("order_items.line_total", numeric("NO", 12, 2)),
				Map.entry("order_items.created_at", column("timestamp with time zone", "NO")));
	}

	private Set<String> expectedConstraintNames() {
		return Set.of(
				"pk_orders",
				"uq_orders_checkout_idempotency_key",
				"fk_orders_customer",
				"fk_orders_customer_address",
				"ck_orders_order_type",
				"ck_orders_subscription_occurrence",
				"ck_orders_subtotal",
				"ck_orders_tax_amount",
				"ck_orders_delivery_fee",
				"ck_orders_total_amount",
				"ck_orders_wallet_contribution",
				"ck_orders_remaining_amount_due",
				"ck_orders_online_amount_paid",
				"ck_orders_cod_amount_due",
				"ck_orders_refund_amount",
				"ck_orders_currency",
				"ck_orders_payment_method",
				"ck_orders_status",
				"ck_orders_total_amount_calculation",
				"pk_order_items",
				"fk_order_items_order",
				"fk_order_items_product",
				"fk_order_items_product_variant",
				"ck_order_items_servings",
				"ck_order_items_preparation_option",
				"ck_order_items_quantity",
				"ck_order_items_unit_price",
				"ck_order_items_line_total");
	}

	private ColumnDefinition column(String type, String nullable) {
		return new ColumnDefinition(type, nullable, null, null, null);
	}

	private ColumnDefinition numeric(String nullable, int precision, int scale) {
		return new ColumnDefinition("numeric", nullable, precision, scale, null);
	}

	private Integer nullableInteger(ResultSet resultSet, String columnName) throws SQLException {
		int value = resultSet.getInt(columnName);
		return resultSet.wasNull() ? null : value;
	}

	private UUID insertCustomer(Connection connection) throws SQLException {
		UUID customerId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO customers (id, phone, display_name)
				VALUES (?, ?, 'Order migration test')
				""")) {
			statement.setObject(1, customerId);
			statement.setString(2, "+91" + UUID.randomUUID().toString().replace("-", "").substring(0, 10));
			statement.executeUpdate();
		}
		return customerId;
	}

	private UUID insertAddress(Connection connection, UUID customerId) throws SQLException {
		UUID addressId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO customer_addresses (
				    id, customer_id, recipient_name, phone, address_line1, city, state, postal_code
				)
				VALUES (?, ?, 'Original saved recipient', '+911234567890', 'Original saved address',
				        'Delhi', 'Delhi', '110001')
				""")) {
			statement.setObject(1, addressId);
			statement.setObject(2, customerId);
			statement.executeUpdate();
		}
		return addressId;
	}

	private UUID insertOrder(
			Connection connection,
			UUID customerId,
			String idempotencyKey,
			String orderType,
			UUID occurrenceId,
			String status,
			String paymentMethod,
			BigDecimal subtotal,
			BigDecimal deliveryFee,
			BigDecimal total,
			UUID addressId) throws SQLException {
		UUID orderId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO orders (
				    id, customer_id, checkout_idempotency_key, order_type, subscription_occurrence_id,
				    customer_address_id, delivery_recipient_name, delivery_phone, delivery_address_line1,
				    delivery_city, delivery_state, delivery_postal_code, subtotal, tax_breakdown,
				    tax_amount, delivery_fee, total_amount, remaining_amount_due, currency,
				    payment_method, status
				)
				VALUES (?, ?, ?, ?, ?, ?, 'Snapshot recipient', '+911234567890', 'Snapshot address',
				        'Delhi', 'Delhi', '110001', ?, '{}'::jsonb, 0, ?, ?, ?, 'INR', ?, ?)
				""")) {
			statement.setObject(1, orderId);
			statement.setObject(2, customerId);
			statement.setString(3, idempotencyKey);
			statement.setString(4, orderType);
			if (occurrenceId == null) {
				statement.setNull(5, java.sql.Types.OTHER);
			} else {
				statement.setObject(5, occurrenceId);
			}
			if (addressId == null) {
				statement.setNull(6, java.sql.Types.OTHER);
			} else {
				statement.setObject(6, addressId);
			}
			statement.setBigDecimal(7, subtotal);
			statement.setBigDecimal(8, deliveryFee);
			statement.setBigDecimal(9, total);
			statement.setBigDecimal(10, total);
			statement.setString(11, paymentMethod);
			statement.setString(12, status);
			statement.executeUpdate();
		}
		return orderId;
	}

	private UUID insertProduct(Connection connection, String name) throws SQLException {
		UUID productId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO products (id, category_id, name, description)
				SELECT ?, id, ?, 'Order snapshot test product'
				FROM product_categories WHERE name = 'RECIPE_KIT'
				""")) {
			statement.setObject(1, productId);
			statement.setString(2, name);
			assertEquals(1, statement.executeUpdate());
		}
		return productId;
	}

	private UUID insertVariant(Connection connection, UUID productId, String label) throws SQLException {
		UUID variantId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO product_variants (
				    id, product_id, variant_label, serving_size, preparation_option, unit_price
				)
				VALUES (?, ?, ?, 2, 'READY_TO_COOK', 12.50)
				""")) {
			statement.setObject(1, variantId);
			statement.setObject(2, productId);
			statement.setString(3, label);
			statement.executeUpdate();
		}
		return variantId;
	}

	private UUID insertOrderItem(Connection connection, UUID orderId, UUID productId, UUID variantId)
			throws SQLException {
		UUID orderItemId = UUID.randomUUID();
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO order_items (
				    id, order_id, product_id, product_variant_id, product_name_snapshot,
				    product_category_snapshot, variant_label_snapshot, included_items_snapshot,
				    servings_snapshot, preparation_option_snapshot, preparation_details_snapshot,
				    quantity, unit_price, line_total
				)
				VALUES (?, ?, ?, ?, 'Original product', 'RECIPE_KIT', 'Original variant',
				        'Fresh ingredients', 2, 'READY_TO_COOK', 'Original preparation details',
				        2, 12.50, 25.00)
				""")) {
			statement.setObject(1, orderItemId);
			statement.setObject(2, orderId);
			statement.setObject(3, productId);
			statement.setObject(4, variantId);
			statement.executeUpdate();
		}
		return orderItemId;
	}

	private String deliverySnapshot(Connection connection, UUID orderId, String column) throws SQLException {
		return queryText(connection, "SELECT " + column + " FROM orders WHERE id = ?", orderId);
	}

	private String itemSnapshot(Connection connection, UUID orderItemId, String column) throws SQLException {
		return queryText(connection, "SELECT " + column + " FROM order_items WHERE id = ?", orderItemId);
	}

	private String queryText(Connection connection, String sql, UUID id) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setObject(1, id);
			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				return resultSet.getString(1);
			}
		}
	}

	private UUID orderAddressId(Connection connection, UUID orderId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement(
				"SELECT customer_address_id FROM orders WHERE id = ?")) {
			statement.setObject(1, orderId);
			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				return resultSet.getObject(1, UUID.class);
			}
		}
	}

	private UUID orderItemReference(Connection connection, UUID orderItemId, String column) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement(
				"SELECT " + column + " FROM order_items WHERE id = ?")) {
			statement.setObject(1, orderItemId);
			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				return resultSet.getObject(1, UUID.class);
			}
		}
	}

	private void assertSqlState(String expectedState, SqlOperation operation) {
		SQLException exception = assertThrows(SQLException.class, operation::run);
		assertEquals(expectedState, exception.getSQLState());
	}

	private void deleteOrderItems(Connection connection, UUID orderId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM order_items WHERE order_id = ?")) {
			statement.setObject(1, orderId);
			statement.executeUpdate();
		}
	}

	private void deleteOrder(Connection connection, UUID orderId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM orders WHERE id = ?")) {
			statement.setObject(1, orderId);
			statement.executeUpdate();
		}
	}

	private void deleteCustomerOrders(Connection connection, UUID customerId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				DELETE FROM order_items
				WHERE order_id IN (SELECT id FROM orders WHERE customer_id = ?)
				""")) {
			statement.setObject(1, customerId);
			statement.executeUpdate();
		}
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM orders WHERE customer_id = ?")) {
			statement.setObject(1, customerId);
			statement.executeUpdate();
		}
	}

	private void deleteCustomerAddresses(Connection connection, UUID customerId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement(
				"DELETE FROM customer_addresses WHERE customer_id = ?")) {
			statement.setObject(1, customerId);
			statement.executeUpdate();
		}
	}

	private void deleteVariant(Connection connection, UUID variantId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM product_variants WHERE id = ?")) {
			statement.setObject(1, variantId);
			statement.executeUpdate();
		}
	}

	private void deleteProduct(Connection connection, UUID productId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("DELETE FROM products WHERE id = ?")) {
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

	@FunctionalInterface
	private interface SqlOperation {
		void run() throws SQLException;
	}

	private record ColumnDefinition(
			String dataType,
			String nullable,
			Integer numericPrecision,
			Integer numericScale,
			Integer characterMaximumLength) {
	}
}
