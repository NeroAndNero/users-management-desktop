package com.jcaa.usersmanagement.application.report.service;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.report.ReportResult;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;

/** Notifica por correo: consulta, fecha, formato y cantidad de registros. Sin contraseñas. */
public final class ReportNotificationService {

  private final EmailSenderPort sender;

  public ReportNotificationService(final EmailSenderPort sender) {
    this.sender = sender;
  }

  public void notifyReport(final String email, final String recipientName,
              final String format, final ReportResult report) {
    final String subject = "Reporte generado: " + report.queryCode();
    final String body = "<p>Se generó un reporte correctamente.</p>"
        + "<ul><li>Consulta: " + report.queryName() + "</li>"
        + "<li>Fecha: " + report.generatedAt() + "</li>"
        + "<li>Formato: " + format + "</li>"
        + "<li>Cantidad de registros: " + report.rowCount() + "</li></ul>";
    sender.send(new EmailDestinationModel(email, recipientName, subject, body));
  }
}
