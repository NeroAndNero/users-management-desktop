package com.jcaa.usersmanagement.application.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.application.report.port.ReportQueryPort;
import com.jcaa.usersmanagement.application.report.service.ReportQueryService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportQueryServiceTest {

 /** Puerto falso escrito a mano: guarda lo que recibe. */
 private static final class FakePort implements ReportQueryPort {
  ReportQuery lastQuery;
  List<String> lastParameters;

  @Override
  public ReportResult execute(final ReportQuery query, final List<String> parameters) {
   lastQuery = query;
   lastParameters = new ArrayList<>(parameters);
   return new ReportResult(query.code(), query.description(), LocalDateTime.now(),
     List.of("A"), List.of(List.of("1")));
  }
 }

 private final FakePort port = new FakePort();
 private final ReportQueryService service = new ReportQueryService(port);

 @Test
 void executesQueryWithoutParameters() {
  final ReportResult result = service.execute(ReportQuery.PROJECTS_IN_PROGRESS, List.of());
  assertEquals(1, result.rowCount());
  assertEquals(ReportQuery.PROJECTS_IN_PROGRESS, port.lastQuery);
 }

 @Test
 void trimsParametersAndNormalizesRole() {
  service.execute(ReportQuery.EMPLOYEES_BY_ROLE, List.of(" AURORA ", "tester"));
  assertEquals(List.of("AURORA", "TESTER"), port.lastParameters);
 }

 @Test
 void rejectsWrongNumberOfParameters() {
  assertThrows(IllegalArgumentException.class,
    () -> service.execute(ReportQuery.TASKS_BY_PROJECT, List.of()));
 }

 @Test
 void rejectsBlankParameter() {
  assertThrows(IllegalArgumentException.class,
    () -> service.execute(ReportQuery.TASKS_BY_PROJECT, List.of("   ")));
 }

 @Test
 void rejectsInvalidRole() {
  assertThrows(IllegalArgumentException.class,
    () -> service.execute(ReportQuery.EMPLOYEES_BY_ROLE, List.of("AURORA", "GERENTE")));
 }

 @Test
 void rejectsInvalidDateAndReversedRange() {
  assertThrows(IllegalArgumentException.class,
    () -> service.execute(ReportQuery.PROJECTS_COMPLETED_BETWEEN, List.of("15/01/2025", "2025-12-31")));
  assertThrows(IllegalArgumentException.class,
    () -> service.execute(ReportQuery.PROJECTS_COMPLETED_BETWEEN, List.of("2025-12-31", "2025-01-01")));
 }
}
