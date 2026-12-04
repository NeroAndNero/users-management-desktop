package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.report;

import com.jcaa.usersmanagement.application.report.ReportDatabaseException;
import com.jcaa.usersmanagement.application.report.ReportParameter;
import com.jcaa.usersmanagement.application.report.ReportQuery;
import com.jcaa.usersmanagement.application.report.ReportResult;
import com.jcaa.usersmanagement.application.report.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.report.service.ReportQueryService;
import com.jcaa.usersmanagement.infrastructure.adapter.report.export.ExportFormat;
import com.jcaa.usersmanagement.infrastructure.adapter.report.export.ReportExporterRegistry;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ReportConsoleHandler implements OperationHandler {

  private static final Path OUTPUT_DIRECTORY = Path.of("reportes");

  private final ConsoleIO console;
  private final ReportQueryService service;
  private final ReportExporterRegistry exporters;
  private final ReportNotificationService notifications;

  public ReportConsoleHandler(final ConsoleIO console, final ReportQueryService service,
                final ReportExporterRegistry exporters,
                final ReportNotificationService notifications) {
    this.console = console;
    this.service = service;
    this.exporters = exporters;
    this.notifications = notifications;
  }

  @Override
  public void handle() {
    final ReportQuery query = chooseQuery();
    if (query == null) return;

    final ReportResult result = runQuery(query);
    if (result == null) return;
    printResult(result);

    final ExportFormat format = chooseFormat();
    if (format == null) return;

    final Path file = export(result, format);
    if (file == null) return;

    if (console.readOptional("¿Enviar notificación por correo? (s/n): ").equalsIgnoreCase("s")) {
      sendNotification(result, format, file);
    }
  }

  private ReportQuery chooseQuery() {
    final ReportQuery[] all = ReportQuery.values();
    console.println("--- Consultas del CEA ---");
    for (int i = 0; i < all.length; i++) {
      console.printf("[%d] %s - %s%n", i + 1, all[i].code(), all[i].description());
    }
    final int choice = console.readInt("Consulta: ");
    if (choice < 1 || choice > all.length) {
      console.println("Consulta inválida.");
      return null;
    }
    return all[choice - 1];
  }

  private ReportResult runQuery(final ReportQuery query) {
    final List<String> filters = new ArrayList<>();
    for (final ReportParameter parameter : query.parameters()) {
      filters.add(console.readRequired(parameter.label() + ": "));
    }
    try {
      return service.execute(query, filters);
    } catch (final IllegalArgumentException ex) {
      console.println("Filtro inválido: " + ex.getMessage());
    } catch (final ReportDatabaseException ex) {
      console.println("FALLO DE BASE DE DATOS: " + ex.getMessage());
      console.println("Puedes volver a intentarlo más tarde desde el menú.");
    }
    return null;
  }

  private void printResult(final ReportResult result) {
    console.println(result.queryName() + " | Registros: " + result.rowCount());
    console.println(String.join(" | ", result.columns()));
    for (final List<String> row : result.rows()) {
      console.println(String.join(" | ", row));
    }
  }

  private ExportFormat chooseFormat() {
    console.println("Exportar: [1] JSON  [2] Excel  [3] PDF");
    return switch (console.readInt("Formato: ")) {
      case 1 -> ExportFormat.JSON;
      case 2 -> ExportFormat.EXCEL;
      case 3 -> ExportFormat.PDF;
      default -> {
        console.println("Formato inválido.");
        yield null;
      }
    };
  }

  private Path export(final ReportResult result, final ExportFormat format) {
    try {
      final Path file = exporters.get(format).export(result, OUTPUT_DIRECTORY);
      console.println("EXPORTACIÓN: OK. Archivo: " + file.toAbsolutePath());
      return file;
    } catch (final RuntimeException ex) {
      console.println("EXPORTACIÓN: FALLÓ. " + ex.getMessage());
      return null;
    }
  }

  private void sendNotification(final ReportResult result, final ExportFormat format, final Path file) {
    final String email = console.readRequired("Correo destino: ");
    final String name = console.readRequired("Nombre del destinatario: ");
    try {
      notifications.notifyReport(email, name, format.name(), result);
      console.println("NOTIFICACIÓN: OK. Correo enviado a " + email);
    } catch (final RuntimeException ex) {
      console.println("NOTIFICACIÓN: FALLÓ. " + ex.getMessage());
      console.println("El archivo se conserva en: " + file.toAbsolutePath());
    }
  }
}
