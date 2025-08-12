package com.bookstore.service;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.kernel.pdf.PdfDocument;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.Map;

@Service
public class ReportExportService {

    // 🔹 Generate PDF file stream
    public ByteArrayInputStream exportSalesReportToPDF(Map<String, Object> report) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfDocument pdf = new PdfDocument(new PdfWriter(out));
        Document doc = new Document(pdf);

        doc.add(new Paragraph("Sales Report")
                .setBold()
                .setFontSize(16));

        for (Map.Entry<String, Object> entry : report.entrySet()) {
            doc.add(new Paragraph(entry.getKey() + ": " + entry.getValue()));
        }

        doc.close();
        return new ByteArrayInputStream(out.toByteArray());
    }

    // 🔹 Generate Excel file stream
    public ByteArrayInputStream exportSalesReportToExcel(Map<String, Object> report) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sales Report");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Metric");
        header.createCell(1).setCellValue("Value");

        int rowIdx = 1;
        for (Map.Entry<String, Object> entry : report.entrySet()) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(String.valueOf(entry.getValue()));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        return new ByteArrayInputStream(out.toByteArray());
    }
}
