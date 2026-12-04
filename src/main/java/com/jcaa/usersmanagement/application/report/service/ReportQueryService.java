package com.jcaa.usersmanagement.application.report.service;

import com.jcaa.usersmanagement.application.report.ReportParameter;
import com.jcaa.usersmanagement.application.report.ReportQuery;
import com.jcaa.usersmanagement.application.report.ReportResult;
import com.jcaa.usersmanagement.application.report.port.ReportQueryPort;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ReportQueryService {

  private static final Set<String> ROLES = Set.of("DESARROLLADOR", "ANALISTA", "TESTER");

  private final ReportQueryPort port;

  public ReportQueryService(final ReportQueryPort port) {
    this.port = port;
  }

  /** Valida los filtros y delega al puerto. Lanza IllegalArgumentException si son inválidos. */
  public ReportResult execute(final ReportQuery query, final List<String> rawParameters) {
    final List<ReportParameter> spec = query.parameters();
    if (rawParameters == null || rawParameters.size() != spec.size()) {
      throw new IllegalArgumentException(
          "La consulta " + query.code() + " requiere " + spec.size() + " filtro(s).");
    }
    final List<String> params = new ArrayList<>();
    for (int i = 0; i < spec.size(); i++) {
      final String value = rawParameters.get(i) == null ? "" : rawParameters.get(i).trim();
      if (value.isEmpty()) {
        throw new IllegalArgumentException("El filtro '" + spec.get(i).label() + "' es obligatorio.");
      }
      if (spec.get(i).type() == ReportParameter.Type.DATE) {
        parseDate(value);
      }
      params.add(value);
    }
    if (query == ReportQuery.EMPLOYEES_BY_ROLE) {
      final String role = params.get(1).toUpperCase(Locale.ROOT);
      if (!ROLES.contains(role)) {
        throw new IllegalArgumentException("Rol inválido. Use DESARROLLADOR, ANALISTA o TESTER.");
      }
      params.set(1, role);
    }
    if (query == ReportQuery.PROJECTS_COMPLETED_BETWEEN
        && parseDate(params.get(0)).isAfter(parseDate(params.get(1)))) {
      throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a 'hasta'.");
    }
    return port.execute(query, List.copyOf(params));
  }

  private static LocalDate parseDate(final String value) {
    try {
      return LocalDate.parse(value);
    } catch (final DateTimeParseException ex) {
      throw new IllegalArgumentException("Fecha inválida '" + value + "'. Use el formato AAAA-MM-DD.");
    }
  }
}
