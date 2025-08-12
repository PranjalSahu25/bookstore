/*
package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin("*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // ✅ 4.1 - Sales Report
    @GetMapping("/sales")
    public ResponseEntity<Map<String, Object>> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        double revenue = reportService.getTotalRevenue(start, end);
        int totalOrders = reportService.getTotalOrders(start, end);
        double avgOrderValue = reportService.getAverageOrderValue(start, end);

        Map<String, Object> response = new HashMap<>();
        response.put("totalRevenue", revenue);
        response.put("totalOrders", totalOrders);
        response.put("averageOrderValue", avgOrderValue);
        response.put("startDate", start);
        response.put("endDate", end);

        return ResponseEntity.ok(response);
    }

    // ✅ 4.2 - Best Selling Books Report
    @GetMapping("/best-sellers")
    public ResponseEntity<List<Map<String, Object>>> getBestSellingBooksReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        List<Map<String, Object>> bestSellingBooks = reportService.getBestSellingBooks(start, end);
        return ResponseEntity.ok(bestSellingBooks);
    }
 // ReportController.java
    @GetMapping("/low-stock")
    public ResponseEntity<List<Book>> getLowStockBooks(@RequestParam(defaultValue = "5") int threshold) {
        return ResponseEntity.ok(reportService.getLowStockBooks(threshold));
    }
 // ✅ 4.4.1 - Most active customers by order count
    @GetMapping("/top-customers/orders")
    public ResponseEntity<List<Map<String, Object>>> getTopCustomersByOrderCount() {
        return ResponseEntity.ok(reportService.getTopCustomersByOrders());
    }

    // ✅ 4.4.2 - Top spenders by revenue
    @GetMapping("/top-customers/spending")
    public ResponseEntity<List<Map<String, Object>>> getTopCustomersBySpending() {
        return ResponseEntity.ok(reportService.getTopCustomersBySpending());
    }
    @GetMapping("/revenue/books")
    public ResponseEntity<List<Map<String, Object>>> getRevenueByBook(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        List<Map<String, Object>> revenueData = reportService.getRevenueByBook(start, end);
        return ResponseEntity.ok(revenueData);
    }

}*/
package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.ReportExportService;
import com.bookstore.service.ReportService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin("*")
public class ReportController {

    private final ReportService reportService;
    private final ReportExportService exportService;

    public ReportController(ReportService reportService, ReportExportService exportService) {
        this.reportService = reportService;
        this.exportService = exportService;
    }

    // ✅ 4.1 - Sales Report
    @GetMapping("/sales")
    public ResponseEntity<Map<String, Object>> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        double revenue = reportService.getTotalRevenue(start, end);
        int totalOrders = reportService.getTotalOrders(start, end);
        double avgOrderValue = reportService.getAverageOrderValue(start, end);

        Map<String, Object> response = new HashMap<>();
        response.put("totalRevenue", revenue);
        response.put("totalOrders", totalOrders);
        response.put("averageOrderValue", avgOrderValue);
        response.put("startDate", start);
        response.put("endDate", end);

        return ResponseEntity.ok(response);
    }

    // ✅ 4.2 - Best Selling Books Report
    @GetMapping("/best-sellers")
    public ResponseEntity<List<Map<String, Object>>> getBestSellingBooksReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.getBestSellingBooks(start, end));
    }

    // ✅ 4.3 - Low Stock Books
    @GetMapping("/low-stock")
    public ResponseEntity<List<Book>> getLowStockBooks(@RequestParam(defaultValue = "5") int threshold) {
        return ResponseEntity.ok(reportService.getLowStockBooks(threshold));
    }

    // ✅ 4.4.1 - Top Customers by Order Count
    @GetMapping("/top-customers/orders")
    public ResponseEntity<List<Map<String, Object>>> getTopCustomersByOrderCount() {
        return ResponseEntity.ok(reportService.getTopCustomersByOrders());
    }

    // ✅ 4.4.2 - Top Customers by Spending
    @GetMapping("/top-customers/spending")
    public ResponseEntity<List<Map<String, Object>>> getTopCustomersBySpending() {
        return ResponseEntity.ok(reportService.getTopCustomersBySpending());
    }

    // ✅ 4.5.1 - Revenue by Book
    @GetMapping("/revenue/books")
    public ResponseEntity<List<Map<String, Object>>> getRevenueByBook(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.getRevenueByBook(start, end));
    }

    // ✅ 4.5.2 - Revenue by Category (Genre)
    @GetMapping("/revenue/categories")
    public ResponseEntity<List<Map<String, Object>>> getRevenueByCategory(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.getRevenueByCategory(start, end));
    }

    // ✅ 4.5.3 - Revenue by Time Period (daily, weekly, monthly)
    @GetMapping("/revenue/time-period")
    public ResponseEntity<Map<String, Double>> getRevenueByTimePeriod(
            @RequestParam String period,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.getRevenueByTimePeriod(period, start, end));
    }

    // ✅ 4.6 - Export Sales Report as PDF
    @GetMapping("/sales/pdf")
    public ResponseEntity<InputStreamResource> exportSalesReportToPDF(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) throws Exception {

        Map<String, Object> report = reportService.getSalesReport(start, end);
        ByteArrayInputStream pdfStream = exportService.exportSalesReportToPDF(report);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=sales-report.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfStream));
    }

    // ✅ 4.6 - Export Sales Report as Excel
    @GetMapping("/sales/excel")
    public ResponseEntity<InputStreamResource> exportSalesReportToExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) throws Exception {

        Map<String, Object> report = reportService.getSalesReport(start, end);
        ByteArrayInputStream excelStream = exportService.exportSalesReportToExcel(report);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=sales-report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(excelStream));
    }
}
