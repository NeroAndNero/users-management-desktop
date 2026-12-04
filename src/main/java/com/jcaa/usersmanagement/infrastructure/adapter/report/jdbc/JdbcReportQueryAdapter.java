package com.jcaa.usersmanagement.infrastructure.adapter.report.jdbc;

import com.jcaa.usersmanagement.application.report.ReportDatabaseException;
import com.jcaa.usersmanagement.application.report.ReportParameter;
import com.jcaa.usersmanagement.application.report.ReportQuery;
import com.jcaa.usersmanagement.application.report.ReportResult;
import com.jcaa.usersmanagement.application.report.port.ReportQueryPort;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Adaptador de salida JDBC (sin ORM). Una conexión corta por consulta. */
public final class JdbcReportQueryAdapter implements ReportQueryPort {

  private final String url;
  private final String user;
  private final String password;

  public JdbcReportQueryAdapter(final String url, final String user, final String password) {
    this.url = url;
    this.user = user;
    this.password = password;
  }

  @Override
  public ReportResult execute(final ReportQuery query, final List<String> parameters) {
    try (Connection cn = DriverManager.getConnection(url, user, password);
      PreparedStatement st = cn.prepareStatement(sqlFor(query))) {
      bind(st, query.parameters(), parameters);
      try (ResultSet rs = st.executeQuery()) {
        return toResult(query, rs);
      }
    } catch (final SQLException ex) {
      throw new ReportDatabaseException("No se pudo consultar la base de datos: " + ex.getMessage(), ex);
    }
  }

  private static void bind(final PreparedStatement st, final List<ReportParameter> spec,
              final List<String> values) throws SQLException {
    for (int i = 0; i < spec.size(); i++) {
      if (spec.get(i).type() == ReportParameter.Type.DATE) {
        st.setDate(i + 1, java.sql.Date.valueOf(LocalDate.parse(values.get(i))));
      } else {
        st.setString(i + 1, values.get(i));
      }
    }
  }

  private static ReportResult toResult(final ReportQuery query, final ResultSet rs) throws SQLException {
    final ResultSetMetaData md = rs.getMetaData();
    final List<String> columns = new ArrayList<>();
    for (int i = 1; i <= md.getColumnCount(); i++) {
      columns.add(md.getColumnLabel(i));
    }
    final List<List<String>> rows = new ArrayList<>();
    while (rs.next()) {
      final List<String> row = new ArrayList<>();
      for (int i = 1; i <= md.getColumnCount(); i++) {
        final Object value = rs.getObject(i);
        row.add(value == null ? "" : value.toString());
      }
      rows.add(row);
    }
    return new ReportResult(query.code(), query.description(), LocalDateTime.now(), columns, rows);
  }

  private static String sqlFor(final ReportQuery query) {
    return switch (query) {
      case PROJECTS_IN_PROGRESS -> """
        SELECT NombreEnClave, DenominacionComercial, FechaInicio, Estado
        FROM PROYECTO
        WHERE Estado = 'EN_CURSO'
        ORDER BY FechaInicio DESC""";
      case TASKS_BY_PROJECT -> """
        SELECT t.CodigoTarea, t.Descripcion, t.Tipo, t.FechaInicioEstimada,
           t.DuracionEstimada, t.Fase
        FROM TAREA t
        JOIN PROYECTO p ON p.NombreEnClave = t.NombreEnClave
        WHERE p.NombreEnClave = ?
        ORDER BY t.FechaInicioEstimada, t.CodigoTarea""";
      case EMPLOYEES_BY_TASK -> """
        SELECT e.DNI, CONCAT(e.Nombres, ' ', e.Apellidos) AS Empleado,
           e.FechaContratacion, a.TiempoDedicado
        FROM ASIGNADO_A a
        JOIN EMPLEADO e ON e.DNI = a.DNI
        JOIN TAREA t ON t.CodigoTarea = a.CodigoTarea
        WHERE t.NombreEnClave = ? AND t.CodigoTarea = ?
        ORDER BY e.Apellidos, e.Nombres""";
      case DOCUMENTS_BY_TASK -> """
        SELECT d.CodigoDocumento, d.Descripcion, d.Tipo
        FROM DOCUMENTO d
        JOIN TAREA t ON t.CodigoTarea = d.CodigoTarea
        WHERE t.NombreEnClave = ? AND t.CodigoTarea = ?
        ORDER BY d.CodigoDocumento""";
      case DOCUMENT_VERSIONS -> """
        SELECT v.CodigoDocumento, v.NumeroVersion, v.FechaVersion, v.DescripcionCambio,
           CONCAT(e.Nombres, ' ', e.Apellidos) AS Responsable
        FROM VERSION_DOCUMENTO v
        JOIN DOCUMENTO d ON d.CodigoDocumento = v.CodigoDocumento
        JOIN EMPLEADO e ON e.DNI = v.DNIResponsable
        WHERE d.CodigoTarea = ? AND d.CodigoDocumento = ?
        ORDER BY v.NumeroVersion""";
      case EMPLOYEES_BY_ROLE -> """
        SELECT e.DNI, CONCAT(e.Nombres, ' ', e.Apellidos) AS Empleado, r.Rol, e.Correo,
           (SELECT GROUP_CONCAT(tl.Telefono SEPARATOR ', ')
             FROM EMPLEADO_TELEFONO tl WHERE tl.DNI = e.DNI) AS Telefonos
        FROM EMPLEADO e
        JOIN (SELECT DNI, 'DESARROLLADOR' AS Rol FROM DESARROLLADOR
           UNION ALL SELECT DNI, 'ANALISTA' FROM ANALISTA
           UNION ALL SELECT DNI, 'TESTER' FROM TESTER) r ON r.DNI = e.DNI
        WHERE e.DNI IN (SELECT a.DNI FROM ASIGNADO_A a
                JOIN TAREA t ON t.CodigoTarea = a.CodigoTarea
                WHERE t.NombreEnClave = ?)
         AND r.Rol = ?
        ORDER BY e.Apellidos, e.Nombres""";
      case PROJECTS_COMPLETED_BETWEEN -> """
        SELECT NombreEnClave, DenominacionComercial, FechaInicio, FechaFinalizacion, Estado
        FROM PROYECTO
        WHERE Estado = 'COMPLETADO' AND FechaFinalizacion BETWEEN ? AND ?
        ORDER BY FechaFinalizacion""";
      case EMPLOYEE_WORKLOAD -> """
        SELECT e.DNI, CONCAT(e.Nombres, ' ', e.Apellidos) AS Empleado,
           COUNT(a.CodigoTarea) AS TareasAsignadas,
           COALESCE(SUM(a.TiempoDedicado), 0) AS HorasDedicadas,
           COALESCE(SUM(t.DuracionEstimada), 0) AS DiasEstimadosTareas
        FROM EMPLEADO e
        LEFT JOIN ASIGNADO_A a ON a.DNI = e.DNI
        LEFT JOIN TAREA t ON t.CodigoTarea = a.CodigoTarea
        WHERE e.Activo = 1
        GROUP BY e.DNI, e.Nombres, e.Apellidos
        ORDER BY TareasAsignadas DESC, e.Apellidos""";
    };
  }
}
