package com.mealbox.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.mock.env.MockEnvironment;

class DatabaseEnvironmentConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
			.withUserConfiguration(DatabaseEnvironmentConfiguration.class);

	@Test
	void requiresDatabaseUsername() {
		contextRunner.withInitializer(context -> context.setEnvironment(databaseEnvironment(false, true, false)))
				.run(context -> {
					Throwable failure = context.getStartupFailure();
			assertNotNull(failure);
					assertEquals("Required environment variable DB_USERNAME must be set.", rootCause(failure).getMessage());
				});
	}

	@Test
	void requiresDatabasePasswordVariableButAllowsEmptyValue() {
		contextRunner.withInitializer(context -> context.setEnvironment(databaseEnvironment(true, false, false)))
				.run(context -> {
					Throwable failure = context.getStartupFailure();
			assertNotNull(failure);
					assertEquals(
							"Required environment variable DB_PASSWORD must be set; use an empty value when no password is required.",
							rootCause(failure).getMessage());
				});
	}

	@Test
	void bindsValidSettingsAndAllowsExplicitEmptyPassword() {
		contextRunner.withInitializer(context -> context.setEnvironment(databaseEnvironment(true, true, false)))
				.run(context -> {
					assertDoesNotThrow(() -> {
						DatabaseProperties properties = context.getBean(DatabaseProperties.class);
						assertEquals("localhost", properties.getHost());
						assertEquals(5433, properties.getPort());
						assertEquals("mealbox_dev", properties.getName());
						assertEquals("local_role", properties.getUsername());
						assertEquals("", properties.getPassword());
					});
				});
	}

	@Test
	void rejectsInvalidDatabasePortDuringStartup() {
		contextRunner.withInitializer(context -> context.setEnvironment(databaseEnvironment(true, true, true)))
				.run(context -> {
					Throwable failure = context.getStartupFailure();
			assertNotNull(failure);
					assertTrue(rootCause(failure).getMessage().contains(
							"Invalid configuration property 'mealbox.database.port': must be between 1 and 65535."));
			assertFalse(exceptionMessages(failure).contains("local_secret"));
				});
	}

	private static MockEnvironment databaseEnvironment(
			boolean includeUsername,
			boolean includePassword,
			boolean invalidPort) {
		MockEnvironment environment = new MockEnvironment()
				.withProperty("mealbox.database.host", "localhost")
				.withProperty("mealbox.database.port", invalidPort ? "65536" : "5433")
				.withProperty("mealbox.database.name", "mealbox_dev")
				.withProperty("mealbox.database.username", "local_role")
				.withProperty("mealbox.database.password", includePassword && invalidPort ? "local_secret" : "");
		if (includeUsername) {
			environment.setProperty("DB_USERNAME", "local_role");
		}
		if (includePassword) {
			environment.setProperty("DB_PASSWORD", invalidPort ? "local_secret" : "");
		}
		return environment;
	}

	private static Throwable rootCause(Throwable failure) {
		Throwable cause = failure;
		while (cause.getCause() != null) {
			cause = cause.getCause();
		}
		return cause;
	}

	private static String exceptionMessages(Throwable failure) {
		StringBuilder messages = new StringBuilder();
		for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
			messages.append(cause.getMessage());
		}
		return messages.toString();
	}
}
