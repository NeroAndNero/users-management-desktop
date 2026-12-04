package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EnvironmentSettings")
class EnvironmentSettingsTest {

  // application.properties de src/test/resources: db.host=localhost, db.port=3306
  private final AppProperties properties = new AppProperties();

  @Test
  @DisplayName("get() prefers the environment variable over the properties file")
  void shouldPreferEnvironmentVariable() {
    final EnvironmentSettings settings =
        new EnvironmentSettings(properties, Map.of("DB_HOST", "remote.example.com")::get);

    assertEquals("remote.example.com", settings.get("db.host"));
  }

  @Test
  @DisplayName("get() falls back to the properties file when the variable is missing or blank")
  void shouldFallBackToPropertiesFile() {
    final EnvironmentSettings missing = new EnvironmentSettings(properties, key -> null);
    final EnvironmentSettings blank = new EnvironmentSettings(properties, key -> "  ");

    assertEquals("localhost", missing.get("db.host"));
    assertEquals("localhost", blank.get("db.host"));
  }

  @Test
  @DisplayName("getInt() parses the environment value and maps dotted keys to variable names")
  void shouldParseIntegersAndMapNames() {
    final EnvironmentSettings settings =
        new EnvironmentSettings(
            properties, Map.of("SMTP_FROM_ADDRESS", "a@b.c", "DB_PORT", "4000")::get);

    assertEquals(4000, settings.getInt("db.port"));
    assertEquals("a@b.c", settings.get("smtp.from.address"));
    assertEquals("SMTP_FROM_ADDRESS", EnvironmentSettings.toEnvironmentName("smtp.from.address"));
  }
}
