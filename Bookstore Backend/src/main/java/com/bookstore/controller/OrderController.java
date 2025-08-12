package com.bookstore.controller;

import com.bookstore.model.Order;
import com.bookstore.service.OrderService;
import com.bookstore.service.InvoiceService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public OrderController(OrderService orderService, InvoiceService invoiceService) {
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    // ✅ NEW: Place Order using JWT-based email
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/place")
    public ResponseEntity<Order> placeOrderByEmail(Authentication authentication) {
        String email = authentication.getName();
        Order order = orderService.placeOrderByEmail(email);
        return ResponseEntity.ok(order);
    }

    // Existing legacy endpoint
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/place/{userId}")
    public Order placeOrder(@PathVariable Long userId) {
        return orderService.placeOrder(userId);
    }

    // ✅ Get all orders (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // ✅ Update order status (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{orderId}/status")
    public Order updateStatus(@PathVariable Long orderId, @RequestParam String status) {
        return orderService.updateStatus(orderId, status);
    }

    // ✅ Update payment status (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{orderId}/payment-status")
    public Order updatePaymentStatus(@PathVariable Long orderId, @RequestParam String paymentStatus) {
        return orderService.updatePaymentStatus(orderId, paymentStatus);
    }

    // ✅ Download invoice (Customer or Admin)
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @GetMapping("/{orderId}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long orderId, Authentication authentication) {
        Order order = orderService.getOrderById(orderId);
        String loggedInEmail = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        String ownerEmail = orderService.getUserEmailByOrder(order);
        if (!isAdmin && !loggedInEmail.equalsIgnoreCase(ownerEmail)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }

        byte[] pdfBytes = invoiceService.generateInvoicePdf(orderId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice_" + orderId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
