package com.jcaa.usersmanagement.application.report.port;

import com.jcaa.usersmanagement.application.report.ReportQuery;
import com.jcaa.usersmanagement.application.report.ReportResult;
import java.util.List;

/** Puerto de salida: ejecuta una consulta del CEA y devuelve filas como texto. */
public interface ReportQueryPort {
  ReportResult execute(ReportQuery query, List<String> parameters);
}
