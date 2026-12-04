package com.jcaa.usersmanagement.infrastructure.adapter.report.export;

import com.jcaa.usersmanagement.application.report.ReportResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

/** PDFBox 2.x. Pagina automáticamente; quita tildes porque la fuente estándar es solo ASCII. */
public final class PdfReportExporter implements ReportExporter {

  @Override
  public ExportFormat format() { return ExportFormat.PDF; }

  @Override
  public Path export(final ReportResult report, final Path directory) {
    try {
      Files.createDirectories(directory);
      final Path file = directory.resolve(report.queryCode() + "-" + System.currentTimeMillis() + ".pdf");
      try (PDDocument pdf = new PDDocument()) {
        int index = 0;
        boolean firstPage = true;
        do {
          final PDPage page = new PDPage();
          pdf.addPage(page);
          try (PDPageContentStream cs = new PDPageContentStream(pdf, page)) {
            writeLine(cs, report.queryName(), 750, 12, true);
            writeLine(cs, "Generado: " + report.generatedAt()
                + " | Registros: " + report.rowCount(), 730, 8, false);
            writeLine(cs, String.join(" | ", report.columns()), 710, 7, true);
            float y = 695;
            while (index < report.rows().size() && y >= 45) {
              writeLine(cs, String.join(" | ", report.rows().get(index)), y, 7, false);
              index++;
              y -= 13;
            }
          }
          firstPage = false;
        } while (index < report.rows().size() || firstPage);
        pdf.save(file.toFile());
      }
      return file;
    } catch (final Exception ex) {
      throw new IllegalStateException("No se pudo exportar PDF: " + ex.getMessage(), ex);
    }
  }

  private static void writeLine(final PDPageContentStream cs, final String text, final float y,
                 final int size, final boolean bold) throws IOException {
    String safe = text == null ? "" : Normalizer.normalize(text, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .replaceAll("[^\\x20-\\x7E]", "?");
    if (safe.length() > 115) safe = safe.substring(0, 115);
    cs.beginText();
    cs.setFont(bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA, size);
    cs.newLineAtOffset(40, y);
    cs.showText(safe);
    cs.endText();
  }
}
