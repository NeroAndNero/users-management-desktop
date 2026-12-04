package com.jcaa.usersmanagement.infrastructure.adapter.report.export;

import com.jcaa.usersmanagement.application.report.ReportResult;
import java.nio.file.Path;

/** Contrato común del patrón Strategy: un exportador por formato. */
public interface ReportExporter {
  ExportFormat format();

  Path export(ReportResult report, Path directory);
}
