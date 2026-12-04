package com.jcaa.usersmanagement.application.report;

/** Falla al consultar la base de datos remota (conexión, SSL, SQL...). */
public class ReportDatabaseException extends RuntimeException {
  public ReportDatabaseException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
