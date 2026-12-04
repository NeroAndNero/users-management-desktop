package com.jcaa.usersmanagement.application.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.report.service.ReportNotificationService;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportNotificationServiceTest {

 @Test
 void sendsOneEmailPerNotification() {
  final List<EmailDestinationModel> sent = new ArrayList<>();
  final EmailSenderPort fake = sent::add;   // ajusta si tu EmailSenderPort tiene otra firma
  final ReportResult report = new ReportResult("Q1", "Proyectos en curso",
    LocalDateTime.now(), List.of("A"), List.of(List.of("x")));

  new ReportNotificationService(fake).notifyReport("prueba@correo.test", "Docente", "PDF", report);

  assertEquals(1, sent.size());
 }
}
