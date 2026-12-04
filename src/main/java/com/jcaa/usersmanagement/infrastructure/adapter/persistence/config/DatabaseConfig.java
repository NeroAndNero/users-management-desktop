package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

public record DatabaseConfig(
    String host, int port, String databaseName, String username, String password) {
  // sslMode=REQUIRED: los proveedores remotos (Aiven, TiDB Cloud...) exigen TLS.
  // Los timeouts evitan que la consola se cuelgue si el servidor no responde.
  private static final String URL_TEMPLATE =
      "jdbc:mysql://%s:%d/%s?sslMode=REQUIRED&serverTimezone=UTC&allowPublicKeyRetrieval=true"
          + "&connectTimeout=10000&socketTimeout=15000";

  public String buildJdbcUrl() {
    return String.format(URL_TEMPLATE, host, port, databaseName);
  }
}
