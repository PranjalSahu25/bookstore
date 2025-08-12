package com.bookstore.service;

import com.bookstore.model.CartItem;
import com.bookstore.model.User;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepo;
    private final UserRepository userRepo;

    public CartService(CartRepository cartRepo, UserRepository userRepo) {
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
    }

    // ✅ Updated to set userId based on authenticated user's email
    public CartItem addToCart(CartItem item, String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        item.setUserId(user.getId()); // ✅ Set correct userId
        return cartRepo.save(item);
    }

    public List<CartItem> getCartItems(Long userId) {
        return cartRepo.findByUserId(userId);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartRepo.deleteByUserId(userId);
    }

    // ✅ ADMIN
    public void deleteAllCartItems() {
        cartRepo.deleteAll();
    }
}
