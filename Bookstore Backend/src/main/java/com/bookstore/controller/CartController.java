package com.bookstore.controller;

import com.bookstore.model.CartItem;
import com.bookstore.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin("*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ✅ Add to cart for authenticated user
    @PostMapping("/{userId}/add")
    public ResponseEntity<CartItem> addToCart(
            @RequestBody CartItem item,
            @PathVariable Long userId,
            Principal principal) {

        String email = principal.getName(); // ✅ Extract email from JWT
        CartItem addedItem = cartService.addToCart(item, email);
        return ResponseEntity.ok(addedItem);
    }

    // ✅ Get cart items by user ID
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCartItems(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    // ✅ Clear cart for specific user
    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<String> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok("Cart cleared for user ID: " + userId);
    }

    // ✅ ADMIN: Delete all cart items
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete-all")
    public ResponseEntity<String> deleteAllCartItems() {
        cartService.deleteAllCartItems();
        return ResponseEntity.ok("All cart items deleted.");
    }
}
