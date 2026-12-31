package com.mealbox.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(DatabaseProperties.class)
public class DatabaseEnvironmentConfiguration {

	public DatabaseEnvironmentConfiguration(Environment environment) {
		String username = environment.getProperty("DB_USERNAME");
		if (username == null || username.isBlank()) {
			throw new IllegalStateException("Required environment variable DB_USERNAME must be set.");
		}
		if (!environment.containsProperty("DB_PASSWORD")) {
			throw new IllegalStateException("Required environment variable DB_PASSWORD must be set; use an empty value when no password is required.");
		}
	}
}
