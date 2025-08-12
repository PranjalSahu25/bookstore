package com.bookstore.service;

import com.bookstore.model.CartItem;
import com.bookstore.model.Order;
import com.bookstore.model.User;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final CartService cartService;
    private final UserRepository userRepo;

    public OrderService(OrderRepository orderRepo, CartService cartService, UserRepository userRepo) {
        this.orderRepo = orderRepo;
        this.cartService = cartService;
        this.userRepo = userRepo;
    }

    // ✅ Secure version using email from JWT (for authenticated CUSTOMER)
    public Order placeOrderByEmail(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return placeOrder(user.getId());
    }

    // ✅ Updated to save cart items in Order
    public Order placeOrder(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<CartItem> items = cartService.getCartItems(userId);

        System.out.println("Cart Items:");
        items.forEach(item -> {
            System.out.println("Book ID: " + item.getBookId() +
                    ", Qty: " + item.getQuantity() +
                    ", Price: " + item.getPrice());
        });

        double total = items.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        System.out.println("Total Amount Calculated: " + total);

        Order order = new Order();
        order.setUserId(userId);
        order.setUserEmail(user.getEmail());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("Pending");
        order.setPaymentStatus("PENDING");
        order.setTotalAmount(total);

        // ✅ Attach cart items to order before saving
        order.setItems(items);

        Order savedOrder = orderRepo.save(order);

        // ✅ Clear the cart after saving order
        cartService.clearCart(userId);

        return savedOrder;
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepo.findByUserId(userId);
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }

    public Order updateStatus(Long orderId, String status) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderRepo.save(order);
    }

    public Order updatePaymentStatus(Long orderId, String paymentStatus) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setPaymentStatus(paymentStatus);
        return orderRepo.save(order);
    }

    public Order getOrderById(Long orderId) {
        return orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public String getUserEmailByOrder(Order order) {
        Long userId = order.getUserId();
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getEmail();
    }

    public void deleteAllOrders() {
        orderRepo.deleteAll();
    }
}
