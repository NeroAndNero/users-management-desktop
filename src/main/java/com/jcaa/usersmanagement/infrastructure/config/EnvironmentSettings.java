package com.jcaa.usersmanagement.infrastructure.config;

import java.util.Locale;
import java.util.function.Function;

/**
 * Lee cada ajuste primero de una variable de entorno (db.host -> DB_HOST) y, si no existe,
 * del archivo application.properties. Así las credenciales reales no viven en el repositorio.
 */
public final class EnvironmentSettings {

  private final AppProperties properties;
  private final Function<String, String> environment;

  public EnvironmentSettings(final AppProperties properties) {
    this(properties, System::getenv);
  }

  // Package-private: permite probar sin tocar las variables reales del sistema.
  EnvironmentSettings(final AppProperties properties, final Function<String, String> environment) {
    this.properties = properties;
    this.environment = environment;
  }

  public String get(final String key) {
    final String fromEnvironment = environment.apply(toEnvironmentName(key));
    if (fromEnvironment != null && !fromEnvironment.isBlank()) {
      return fromEnvironment;
    }
    return properties.get(key);
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }

  static String toEnvironmentName(final String key) {
    return key.toUpperCase(Locale.ROOT).replace('.', '_');
  }
}
