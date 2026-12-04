package com.jcaa.usersmanagement.application.report;

public record ReportParameter(String label, Type type) {

  public enum Type { TEXT, DATE }

  public static ReportParameter text(final String label) {
    return new ReportParameter(label, Type.TEXT);
  }

  public static ReportParameter date(final String label) {
    return new ReportParameter(label, Type.DATE);
  }
}
