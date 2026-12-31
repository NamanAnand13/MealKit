package com.mealbox.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mealbox.database")
public class DatabaseProperties {

	private final String host;
	private final int port;
	private final String name;
	private final String username;
	private final String password;

	public DatabaseProperties(String host, int port, String name, String username, String password) {
		if (host == null || host.isBlank()) {
			throw new IllegalArgumentException(
					"Invalid configuration property 'mealbox.database.host': must not be blank.");
		}
		if (port < 1 || port > 65535) {
			throw new IllegalArgumentException(
					"Invalid configuration property 'mealbox.database.port': must be between 1 and 65535.");
		}
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException(
					"Invalid configuration property 'mealbox.database.name': must not be blank.");
		}

		this.host = host;
		this.port = port;
		this.name = name;
		this.username = username;
		this.password = password;
	}

	public String getHost() {
		return host;
	}

	public int getPort() {
		return port;
	}

	public String getName() {
		return name;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}
}
