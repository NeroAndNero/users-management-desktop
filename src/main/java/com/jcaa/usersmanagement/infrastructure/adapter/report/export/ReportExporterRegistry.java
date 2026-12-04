package com.jcaa.usersmanagement.infrastructure.adapter.report.export;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Selecciona la estrategia según el formato elegido. */
public final class ReportExporterRegistry {

  private final Map<ExportFormat, ReportExporter> exporters = new EnumMap<>(ExportFormat.class);

  public ReportExporterRegistry(final List<ReportExporter> list) {
    for (final ReportExporter exporter : list) {
      exporters.put(exporter.format(), exporter);
    }
  }

  public ReportExporter get(final ExportFormat format) {
    final ReportExporter exporter = exporters.get(format);
    if (exporter == null) {
      throw new IllegalArgumentException("Formato no configurado: " + format);
    }
    return exporter;
  }
}
