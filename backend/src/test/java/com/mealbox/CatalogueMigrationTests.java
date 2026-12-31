package com.mealbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
class CatalogueMigrationTests {

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Flyway flyway;

	@Test
	void migrationMatchesTheApprovedCatalogueSchema() throws SQLException {
		flyway.validate();
		assertEquals(Set.of("1", "2", "3", "4", "5"), Arrays.stream(flyway.info().applied())
				.map(migration -> migration.getVersion().getVersion())
				.collect(Collectors.toSet()));

		try (Connection connection = dataSource.getConnection()) {
			assertEquals(expectedColumns(), columns(connection));
			assertEquals(expectedConstraintNames(), constraintNames(connection));
			assertTrue(constraintDefinitions(connection).get("fk_products_category").contains("ON DELETE RESTRICT"));
			assertTrue(constraintDefinitions(connection).get("fk_product_variants_product").contains("ON DELETE RESTRICT"));
			assertEquals(Set.of("RECIPE_KIT", "FRESH_CUT_KIT"), categoryNames(connection));
			assertEquals(0, rowCount(connection, "products"));
			assertEquals(0, rowCount(connection, "product_variants"));
		}
	}

	@Test
	void variantChecksRejectValuesOutsideApprovedRanges() throws SQLException {
		try (Connection connection = dataSource.getConnection()) {
			UUID productId = UUID.randomUUID();
			try {
				insertRecipeProduct(connection, productId);

				assertVariantRejected(connection, productId, "invalid-serving-size", 3, null, null, new BigDecimal("1.00"));
				assertVariantRejected(connection, productId, "invalid-weight", null, 750, null, new BigDecimal("1.00"));
				assertVariantRejected(connection, productId, "invalid-preparation", null, null, "COOKED", new BigDecimal("1.00"));
				assertVariantRejected(connection, productId, "negative-price", null, null, null, new BigDecimal("-0.01"));
				assertVariantAccepted(connection, productId, "allowed-values", 2, null, "FULLY_PREPARED", new BigDecimal("0.00"));
			} finally {
				try (PreparedStatement statement = connection.prepareStatement("DELETE FROM product_variants WHERE product_id = ?")) {
					statement.setObject(1, productId);
					statement.executeUpdate();
				}
				try (PreparedStatement statement = connection.prepareStatement("DELETE FROM products WHERE id = ?")) {
					statement.setObject(1, productId);
					statement.executeUpdate();
				}
			}
		}
	}

	private Map<String, ColumnDefinition> columns(Connection connection) throws SQLException {
		Map<String, ColumnDefinition> columns = new HashMap<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("""
						SELECT table_name, column_name, data_type, is_nullable, column_default,
						       numeric_precision, numeric_scale
						FROM information_schema.columns
						WHERE table_schema = current_schema()
						  AND table_name IN ('product_categories', 'products', 'product_variants')
						""")) {
			while (resultSet.next()) {
				String key = resultSet.getString("table_name") + "." + resultSet.getString("column_name");
				columns.put(key, new ColumnDefinition(
						resultSet.getString("data_type"),
						resultSet.getString("is_nullable"),
						resultSet.getString("column_default"),
						nullableInteger(resultSet, "numeric_precision"),
						nullableInteger(resultSet, "numeric_scale")));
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
						  AND conrelid IN (
						      'product_categories'::regclass,
						      'products'::regclass,
						      'product_variants'::regclass
						  )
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
						  AND conname IN ('fk_products_category', 'fk_product_variants_product')
						""")) {
			while (resultSet.next()) {
				definitions.put(resultSet.getString("conname"), resultSet.getString("definition"));
			}
		}
		return definitions;
	}

	private Set<String> categoryNames(Connection connection) throws SQLException {
		Set<String> names = new HashSet<>();
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("SELECT name FROM product_categories")) {
			while (resultSet.next()) {
				names.add(resultSet.getString("name"));
			}
		}
		return names;
	}

	private int rowCount(Connection connection, String tableName) throws SQLException {
		try (Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
			resultSet.next();
			return resultSet.getInt(1);
		}
	}

	private void insertRecipeProduct(Connection connection, UUID productId) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO products (id, category_id, name, description)
				SELECT ?, id, 'Test product', 'Test description'
				FROM product_categories
				WHERE name = 'RECIPE_KIT'
				""")) {
			statement.setObject(1, productId);
			assertEquals(1, statement.executeUpdate());
		}
	}

	private void assertVariantRejected(
			Connection connection,
			UUID productId,
			String label,
			Integer servingSize,
			Integer weightGrams,
			String preparationOption,
			BigDecimal unitPrice) {
		SQLException exception = assertThrows(SQLException.class,
				() -> insertVariant(connection, productId, label, servingSize, weightGrams, preparationOption, unitPrice));
		assertEquals("23514", exception.getSQLState());
	}

	private void assertVariantAccepted(
			Connection connection,
			UUID productId,
			String label,
			Integer servingSize,
			Integer weightGrams,
			String preparationOption,
			BigDecimal unitPrice) throws SQLException {
		assertEquals(1, insertVariant(connection, productId, label, servingSize, weightGrams, preparationOption, unitPrice));
	}

	private int insertVariant(
			Connection connection,
			UUID productId,
			String label,
			Integer servingSize,
			Integer weightGrams,
			String preparationOption,
			BigDecimal unitPrice) throws SQLException {
		try (PreparedStatement statement = connection.prepareStatement("""
				INSERT INTO product_variants (
				    id, product_id, variant_label, serving_size, weight_grams,
				    preparation_option, unit_price
				)
				VALUES (?, ?, ?, ?, ?, ?, ?)
				""")) {
			statement.setObject(1, UUID.randomUUID());
			statement.setObject(2, productId);
			statement.setString(3, label);
			setNullableInteger(statement, 4, servingSize);
			setNullableInteger(statement, 5, weightGrams);
			if (preparationOption == null) {
				statement.setNull(6, java.sql.Types.VARCHAR);
			} else {
				statement.setString(6, preparationOption);
			}
			statement.setBigDecimal(7, unitPrice);
			return statement.executeUpdate();
		}
	}

	private void setNullableInteger(PreparedStatement statement, int index, Integer value) throws SQLException {
		if (value == null) {
			statement.setNull(index, java.sql.Types.INTEGER);
		} else {
			statement.setInt(index, value);
		}
	}

	private Integer nullableInteger(ResultSet resultSet, String columnName) throws SQLException {
		int value = resultSet.getInt(columnName);
		return resultSet.wasNull() ? null : value;
	}

	private Map<String, ColumnDefinition> expectedColumns() {
		return Map.ofEntries(
				Map.entry("product_categories.id", new ColumnDefinition("uuid", "NO", null, null, null)),
				Map.entry("product_categories.name", new ColumnDefinition("text", "NO", null, null, null)),
				Map.entry("product_categories.slug", new ColumnDefinition("text", "NO", null, null, null)),
				Map.entry("product_categories.description", new ColumnDefinition("text", "YES", null, null, null)),
				Map.entry("product_categories.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP", null, null)),
				Map.entry("product_categories.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP", null, null)),
				Map.entry("products.id", new ColumnDefinition("uuid", "NO", null, null, null)),
				Map.entry("products.category_id", new ColumnDefinition("uuid", "NO", null, null, null)),
				Map.entry("products.name", new ColumnDefinition("text", "NO", null, null, null)),
				Map.entry("products.description", new ColumnDefinition("text", "NO", null, null, null)),
				Map.entry("products.included_items", new ColumnDefinition("text", "YES", null, null, null)),
				Map.entry("products.preparation_details", new ColumnDefinition("text", "YES", null, null, null)),
				Map.entry("products.is_available", new ColumnDefinition("boolean", "NO", "true", null, null)),
				Map.entry("products.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP", null, null)),
				Map.entry("products.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP", null, null)),
				Map.entry("product_variants.id", new ColumnDefinition("uuid", "NO", null, null, null)),
				Map.entry("product_variants.product_id", new ColumnDefinition("uuid", "NO", null, null, null)),
				Map.entry("product_variants.variant_label", new ColumnDefinition("text", "NO", null, null, null)),
				Map.entry("product_variants.serving_size", new ColumnDefinition("smallint", "YES", null, 16, 0)),
				Map.entry("product_variants.weight_grams", new ColumnDefinition("integer", "YES", null, 32, 0)),
				Map.entry("product_variants.preparation_option", new ColumnDefinition("text", "YES", null, null, null)),
				Map.entry("product_variants.preparation_details", new ColumnDefinition("text", "YES", null, null, null)),
				Map.entry("product_variants.unit_price", new ColumnDefinition("numeric", "NO", null, 12, 2)),
				Map.entry("product_variants.is_available", new ColumnDefinition("boolean", "NO", "true", null, null)),
				Map.entry("product_variants.created_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP", null, null)),
				Map.entry("product_variants.updated_at", new ColumnDefinition("timestamp with time zone", "NO", "CURRENT_TIMESTAMP", null, null)));
	}

	private Set<String> expectedConstraintNames() {
		return Set.of(
				"pk_product_categories",
				"uq_product_categories_name",
				"uq_product_categories_slug",
				"ck_product_categories_name",
				"pk_products",
				"fk_products_category",
				"pk_product_variants",
				"fk_product_variants_product",
				"uq_product_variants_product_label",
				"ck_product_variants_serving_size",
				"ck_product_variants_weight_grams",
				"ck_product_variants_preparation_option",
				"ck_product_variants_unit_price");
	}

	private record ColumnDefinition(
			String dataType,
			String nullable,
			String defaultValue,
			Integer numericPrecision,
			Integer numericScale) {
	}
}
