package com.mealbox;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class ModuleBoundariesTests {

	private static final Path MAIN_SOURCES = Path.of("src/main/java/com/mealbox");
	private static final List<String> MODULES = List.of(
			"catalogue", "customers", "cart", "orders", "administration");
	private static final Pattern PACKAGE_DECLARATION = Pattern.compile("(?m)^package\\s+([\\w.]+)\\s*;");
	private static final Pattern IMPORT_DECLARATION = Pattern.compile(
			"(?m)^\\s*import\\s+(?:static\\s+)?([\\w.]+)\\s*;");

	@Test
	void createsRootApplicationAndInternalPackagesForEachModule() {
		for (String module : MODULES) {
			assertTrue(Files.isRegularFile(MAIN_SOURCES.resolve(module).resolve("package-info.java")),
					"Missing root package documentation for " + module);
			assertTrue(Files.isRegularFile(MAIN_SOURCES.resolve(module).resolve("application/package-info.java")),
					"Missing application package documentation for " + module);
			assertTrue(Files.isRegularFile(MAIN_SOURCES.resolve(module).resolve("internal/package-info.java")),
					"Missing internal package documentation for " + module);
		}
	}

	@Test
	void moduleSourcesImportOtherModulesOnlyThroughApplicationPackages() throws IOException {
		try (Stream<Path> sourceFiles = Files.walk(MAIN_SOURCES)) {
			for (Path sourceFile : sourceFiles.filter(path -> path.toString().endsWith(".java")).toList()) {
				String source = Files.readString(sourceFile);
				Matcher packageMatcher = PACKAGE_DECLARATION.matcher(source);
				if (!packageMatcher.find()) {
					continue;
				}

				String ownerModule = moduleForPackage(packageMatcher.group(1));
				if (ownerModule == null) {
					continue;
				}

				Matcher imports = IMPORT_DECLARATION.matcher(source);
				while (imports.find()) {
					String importedType = imports.group(1);
					String dependencyModule = moduleForPackage(importedType);
					if (dependencyModule != null && !dependencyModule.equals(ownerModule)) {
						assertTrue(importedType.startsWith("com.mealbox." + dependencyModule + ".application."),
								() -> ownerModule + " must not depend on " + importedType
										+ "; cross-module imports must use the public application package");
					}
				}
			}
		}
	}

	private static String moduleForPackage(String packageName) {
		for (String module : MODULES) {
			String modulePackage = "com.mealbox." + module;
			if (packageName.equals(modulePackage) || packageName.startsWith(modulePackage + ".")) {
				return module;
			}
		}
		return null;
	}
}
