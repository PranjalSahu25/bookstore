/*
package com.bookstore.service;
import com.bookstore.model.Book;
import com.bookstore.model.CartItem;
import com.bookstore.model.Order;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderRepository orderRepo;

    public ReportService(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    public List<Order> getOrdersBetweenDates(LocalDate start, LocalDate end) {
        return orderRepo.findByOrderDateBetween(start.atStartOfDay(), end.atTime(23, 59, 59));
    }

    public double getTotalRevenue(LocalDate start, LocalDate end) {
        return getOrdersBetweenDates(start, end).stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }

    public int getTotalOrders(LocalDate start, LocalDate end) {
        return getOrdersBetweenDates(start, end).size();
    }

    public double getAverageOrderValue(LocalDate start, LocalDate end) {
        int totalOrders = getTotalOrders(start, end);
        return totalOrders > 0 ? getTotalRevenue(start, end) / totalOrders : 0;
    }

    // ✅ New: Get Best Selling Books
    public List<Map<String, Object>> getBestSellingBooks(LocalDate start, LocalDate end) {
        List<Order> orders = getOrdersBetweenDates(start, end);
        Map<Long, Integer> bookSales = new HashMap<>();

        for (Order order : orders) {
            for (CartItem item : order.getItems()) {
                Long bookId = item.getBookId();
                int qty = item.getQuantity();
                bookSales.put(bookId, bookSales.getOrDefault(bookId, 0) + qty);
            }
        }

        // Sort by quantity descending
        return bookSales.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("bookId", entry.getKey());
                    result.put("quantitySold", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }
 // ReportService.java
    @Autowired
    private BookRepository bookRepo;

    public List<Book> getLowStockBooks(int threshold) {
        return bookRepo.findByStockLessThan(threshold);
    }
    public List<Map<String, Object>> getTopCustomersByOrders() {
        List<Object[]> results = orderRepo.findTopUsersByOrderCount();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("userEmail", row[0]);
            map.put("orderCount", row[1]);
            response.add(map);
        }
        return response;
    }

    public List<Map<String, Object>> getTopCustomersBySpending() {
        List<Object[]> results = orderRepo.findTopUsersByTotalSpent();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("userEmail", row[0]);
            map.put("totalSpent", row[1]);
            response.add(map);
        }
        return response;
    }
    public List<Map<String, Object>> getRevenueByBook(LocalDate start, LocalDate end) {
        List<Order> orders = getOrdersBetweenDates(start, end);
        Map<Long, Double> revenueMap = new HashMap<>();

        for (Order order : orders) {
            for (CartItem item : order.getItems()) {
                Long bookId = item.getBookId();
                double revenue = item.getPrice() * item.getQuantity();
                revenueMap.put(bookId, revenueMap.getOrDefault(bookId, 0.0) + revenue);
            }
        }

        return revenueMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("bookId", entry.getKey());
                    result.put("revenue", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }
}
    */
package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.CartItem;
import com.bookstore.model.Order;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderRepository orderRepo;

    @Autowired
    private BookRepository bookRepo;

    public ReportService(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    public List<Order> getOrdersBetweenDates(LocalDate start, LocalDate end) {
        return orderRepo.findByOrderDateBetween(start.atStartOfDay(), end.atTime(23, 59, 59));
    }

    public double getTotalRevenue(LocalDate start, LocalDate end) {
        return getOrdersBetweenDates(start, end).stream()
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }

    public int getTotalOrders(LocalDate start, LocalDate end) {
        return getOrdersBetweenDates(start, end).size();
    }

    public double getAverageOrderValue(LocalDate start, LocalDate end) {
        int totalOrders = getTotalOrders(start, end);
        return totalOrders > 0 ? getTotalRevenue(start, end) / totalOrders : 0;
    }

    public List<Map<String, Object>> getBestSellingBooks(LocalDate start, LocalDate end) {
        List<Order> orders = getOrdersBetweenDates(start, end);
        Map<Long, Integer> bookSales = new HashMap<>();

        for (Order order : orders) {
            for (CartItem item : order.getItems()) {
                Long bookId = item.getBookId();
                int qty = item.getQuantity();
                bookSales.put(bookId, bookSales.getOrDefault(bookId, 0) + qty);
            }
        }

        return bookSales.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("bookId", entry.getKey());
                    result.put("quantitySold", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }

    public List<Book> getLowStockBooks(int threshold) {
        return bookRepo.findByStockLessThan(threshold);
    }

    public List<Map<String, Object>> getTopCustomersByOrders() {
        List<Object[]> results = orderRepo.findTopUsersByOrderCount();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("userEmail", row[0]);
            map.put("orderCount", row[1]);
            response.add(map);
        }
        return response;
    }

    public List<Map<String, Object>> getTopCustomersBySpending() {
        List<Object[]> results = orderRepo.findTopUsersByTotalSpent();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("userEmail", row[0]);
            map.put("totalSpent", row[1]);
            response.add(map);
        }
        return response;
    }

    public List<Map<String, Object>> getRevenueByBook(LocalDate start, LocalDate end) {
        List<Order> orders = getOrdersBetweenDates(start, end);
        Map<Long, Double> revenueMap = new HashMap<>();

        for (Order order : orders) {
            for (CartItem item : order.getItems()) {
                Long bookId = item.getBookId();
                double revenue = item.getPrice() * item.getQuantity();
                revenueMap.put(bookId, revenueMap.getOrDefault(bookId, 0.0) + revenue);
            }
        }

        return revenueMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("bookId", entry.getKey());
                    result.put("revenue", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getRevenueByCategory(LocalDate start, LocalDate end) {
        List<Order> orders = getOrdersBetweenDates(start, end);
        Map<String, Double> categoryRevenue = new HashMap<>();

        for (Order order : orders) {
            for (CartItem item : order.getItems()) {
                Optional<Book> bookOpt = bookRepo.findById(item.getBookId());
                if (bookOpt.isPresent()) {
                    String genre = bookOpt.get().getGenre();
                    double revenue = item.getPrice() * item.getQuantity();
                    categoryRevenue.put(genre, categoryRevenue.getOrDefault(genre, 0.0) + revenue);
                }
            }
        }

        return categoryRevenue.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("genre", entry.getKey());
                    result.put("revenue", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }

    // ✅ 4.5.3 - Revenue by Time Period (Daily, Weekly, Monthly)
    public Map<String, Double> getRevenueByTimePeriod(String period, LocalDate start, LocalDate end) {
        List<Order> orders = getOrdersBetweenDates(start, end);
        Map<String, Double> revenueMap = new TreeMap<>();

        for (Order order : orders) {
            LocalDate date = order.getOrderDate().toLocalDate();
            String key;

            switch (period.toLowerCase()) {
                case "daily":
                    key = date.toString();
                    break;
                case "weekly":
                    int weekNumber = date.get(WeekFields.ISO.weekOfWeekBasedYear());
                    key = "Week " + weekNumber + " (" + date.getYear() + ")";
                    break;
                case "monthly":
                    key = date.getMonth().toString() + " " + date.getYear();
                    break;
                default:
                    throw new IllegalArgumentException("Invalid period. Must be daily, weekly, or monthly.");
            }

            revenueMap.put(key, revenueMap.getOrDefault(key, 0.0) + order.getTotalAmount());
        }

        return revenueMap;
    }
 // Add this at the end of ReportService.java

    public Map<String, Object> getSalesReport(LocalDate start, LocalDate end) {
        Map<String, Object> report = new HashMap<>();
        report.put("totalRevenue", getTotalRevenue(start, end));
        report.put("totalOrders", getTotalOrders(start, end));
        report.put("averageOrderValue", getAverageOrderValue(start, end));
        report.put("startDate", start);
        report.put("endDate", end);
        return report;
    }

    
}
