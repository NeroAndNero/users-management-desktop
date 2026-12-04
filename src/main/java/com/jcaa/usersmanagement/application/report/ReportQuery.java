package com.jcaa.usersmanagement.application.report;

import java.util.List;

/** Las 8 consultas del listado del CEA (Q1..Q8 = orden del enunciado). */
public enum ReportQuery {
  PROJECTS_IN_PROGRESS("Q1", "Proyectos en curso", List.of()),
  TASKS_BY_PROJECT("Q2", "Tareas de un proyecto",
      List.of(ReportParameter.text("Nombre en clave del proyecto"))),
  EMPLOYEES_BY_TASK("Q3", "Empleados asignados a una tarea de un proyecto",
      List.of(ReportParameter.text("Nombre en clave del proyecto"),
          ReportParameter.text("Código de la tarea"))),
  DOCUMENTS_BY_TASK("Q4", "Documentos de una tarea de un proyecto",
      List.of(ReportParameter.text("Nombre en clave del proyecto"),
          ReportParameter.text("Código de la tarea"))),
  DOCUMENT_VERSIONS("Q5", "Versiones de un documento de una tarea",
      List.of(ReportParameter.text("Código de la tarea"),
          ReportParameter.text("Código del documento"))),
  EMPLOYEES_BY_ROLE("Q6", "Empleados de un proyecto por rol",
      List.of(ReportParameter.text("Nombre en clave del proyecto"),
          ReportParameter.text("Rol (DESARROLLADOR, ANALISTA o TESTER)"))),
  PROJECTS_COMPLETED_BETWEEN("Q7", "Proyectos completados en un rango de fechas",
      List.of(ReportParameter.date("Fecha de finalización desde (AAAA-MM-DD)"),
          ReportParameter.date("Fecha de finalización hasta (AAAA-MM-DD)"))),
  EMPLOYEE_WORKLOAD("Q8", "Carga de trabajo por empleado", List.of());

  private final String code;
  private final String description;
  private final List<ReportParameter> parameters;

  ReportQuery(final String code, final String description,
        final List<ReportParameter> parameters) {
    this.code = code;
    this.description = description;
    this.parameters = parameters;
  }

  public String code() { return code; }
  public String description() { return description; }
  public List<ReportParameter> parameters() { return parameters; }
}
