package com.jcaa.usersmanagement.infrastructure.adapter.report.export;

import com.jcaa.usersmanagement.application.report.ReportResult;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class JsonReportExporter implements ReportExporter {

  @Override
  public ExportFormat format() { return ExportFormat.JSON; }

  @Override
  public Path export(final ReportResult report, final Path directory) {
    try {
      Files.createDirectories(directory);
      final Path file = directory.resolve(report.queryCode() + "-" + System.currentTimeMillis() + ".json");
      final StringBuilder b = new StringBuilder("{\n");
      b.append("  \"queryCode\": \"").append(escape(report.queryCode())).append("\",\n");
      b.append("  \"queryName\": \"").append(escape(report.queryName())).append("\",\n");
      b.append("  \"generatedAt\": \"").append(report.generatedAt()).append("\",\n");
      b.append("  \"rowCount\": ").append(report.rowCount()).append(",\n");
      b.append("  \"rows\": [");
      for (int i = 0; i < report.rows().size(); i++) {
        b.append(i == 0 ? "\n    {" : ",\n    {");
        final List<String> row = report.rows().get(i);
        for (int j = 0; j < report.columns().size(); j++) {
          if (j > 0) b.append(", ");
          final String column = report.columns().get(j);
          final String value = j < row.size() ? row.get(j) : "";
          b.append('"').append(escape(column)).append("\": ").append(jsonValue(column, value));
        }
        b.append('}');
      }
      b.append(report.rows().isEmpty() ? "]\n}\n" : "\n  ]\n}\n");
      Files.writeString(file, b.toString(), StandardCharsets.UTF_8);
      return file;
    } catch (final Exception ex) {
      throw new IllegalStateException("No se pudo exportar JSON: " + ex.getMessage(), ex);
    }
  }

  private static String jsonValue(final String column, final String value) {
    if (value == null || value.isEmpty()) return "null";
    final boolean identifier = column.equals("DNI") || column.startsWith("Codigo")
        || column.equals("Telefonos");
    if (!identifier && value.matches("-?\\d+(\\.\\d+)?")) return value;
    return "\"" + escape(value) + "\"";
  }

  private static String escape(final String s) {
    return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"")
        .replace("\n", "\\n").replace("\r", "\\r");
  }
}
