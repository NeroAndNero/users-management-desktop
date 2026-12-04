package com.jcaa.usersmanagement.infrastructure.adapter.report.export;

import com.jcaa.usersmanagement.application.report.ReportResult;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public final class ExcelReportExporter implements ReportExporter {

  @Override
  public ExportFormat format() { return ExportFormat.EXCEL; }

  @Override
  public Path export(final ReportResult report, final Path directory) {
    try {
      Files.createDirectories(directory);
      final Path file = directory.resolve(report.queryCode() + "-" + System.currentTimeMillis() + ".xlsx");
      try (Workbook wb = new XSSFWorkbook()) {
        final Sheet sheet = wb.createSheet("Reporte");
        sheet.createRow(0).createCell(0).setCellValue(report.queryName());
        sheet.createRow(1).createCell(0).setCellValue("Generado: " + report.generatedAt()
            + " | Registros: " + report.rowCount());
        final CellStyle bold = wb.createCellStyle();
        final Font font = wb.createFont();
        font.setBold(true);
        bold.setFont(font);
        final Row head = sheet.createRow(3);
        for (int c = 0; c < report.columns().size(); c++) {
          final Cell cell = head.createCell(c);
          cell.setCellValue(report.columns().get(c));
          cell.setCellStyle(bold);
        }
        for (int i = 0; i < report.rows().size(); i++) {
          final Row row = sheet.createRow(i + 4);
          for (int j = 0; j < report.rows().get(i).size(); j++) {
            row.createCell(j).setCellValue(report.rows().get(i).get(j));
          }
        }
        for (int c = 0; c < report.columns().size(); c++) {
          sheet.autoSizeColumn(c);
        }
        try (var out = Files.newOutputStream(file)) {
          wb.write(out);
        }
      }
      return file;
    } catch (final Exception ex) {
      throw new IllegalStateException("No se pudo exportar Excel: " + ex.getMessage(), ex);
    }
  }
}
