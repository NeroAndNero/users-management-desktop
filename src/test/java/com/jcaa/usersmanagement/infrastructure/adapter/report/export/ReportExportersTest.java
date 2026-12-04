package com.jcaa.usersmanagement.infrastructure.adapter.report.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.report.ReportResult;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReportExportersTest {

 @TempDir
 Path tempDir;

 private static ReportResult sample() {
  return new ReportResult("Q3", "Empleados de una tarea", LocalDateTime.of(2026, 12, 1, 10, 0),
    List.of("DNI", "Empleado", "TiempoDedicado"),
    List.of(List.of("1003", "Andrea Torres Díaz", "40.00"),
      List.of("1007", "Daniela Ortiz Lara", "24.50")));
 }

 @Test
 void jsonKeepsAccentsAndWritesNumbersWithoutQuotes() throws Exception {
  final Path file = new JsonReportExporter().export(sample(), tempDir);
  final String json = Files.readString(file, StandardCharsets.UTF_8);
  assertTrue(file.getFileName().toString().endsWith(".json"));
  assertTrue(json.contains("\"rowCount\": 2"));
  assertTrue(json.contains("Díaz"));
  assertTrue(json.contains("\"TiempoDedicado\": 40.00"));
  assertTrue(json.contains("\"DNI\": \"1003\""));
 }

 @Test
 void excelCreatesNonEmptyXlsx() throws Exception {
  final Path file = new ExcelReportExporter().export(sample(), tempDir);
  assertTrue(file.getFileName().toString().endsWith(".xlsx"));
  assertTrue(Files.size(file) > 0);
 }

 @Test
 void pdfCreatesNonEmptyPdf() throws Exception {
  final Path file = new PdfReportExporter().export(sample(), tempDir);
  assertTrue(file.getFileName().toString().endsWith(".pdf"));
  assertTrue(Files.size(file) > 0);
 }

 @Test
 void registryReturnsStrategyByFormatAndFailsForMissingOne() {
  final ReportExporterRegistry registry = new ReportExporterRegistry(List.of(new JsonReportExporter()));
  assertEquals(ExportFormat.JSON, registry.get(ExportFormat.JSON).format());
  assertThrows(IllegalArgumentException.class, () -> registry.get(ExportFormat.PDF));
 }
}
