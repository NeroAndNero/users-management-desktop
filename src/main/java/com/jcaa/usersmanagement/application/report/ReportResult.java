package com.jcaa.usersmanagement.application.report;

import java.time.LocalDateTime;
import java.util.List;

public record ReportResult(String queryCode, String queryName, LocalDateTime generatedAt,
             List<String> columns, List<List<String>> rows) {

  public ReportResult {
    columns = List.copyOf(columns);
    rows = rows.stream().map(List::copyOf).toList();
  }

  public int rowCount() { return rows.size(); }
}
