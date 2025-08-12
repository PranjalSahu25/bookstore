package com.bookstore.service;

import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // ✅ Get current logged-in user
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ✅ Update user profile
    public User updateProfile(User updatedUser) {
        User currentUser = getCurrentUser();
        currentUser.setName(updatedUser.getName());
        currentUser.setEmail(updatedUser.getEmail());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            currentUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        return userRepo.save(currentUser);
    }

    // ✅ Get all users (ADMIN only)
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    // ✅ Delete user by ID (ADMIN only)
    public void deleteUserById(Long id) {
        userRepo.deleteById(id);
    }

    // ✅ Delete all users (ADMIN only)
    public void deleteAllUsers() {
        userRepo.deleteAll();
    }

    // ✅ Get user by email
    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    // ✅ Admin dashboard statistics
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<User> users = userRepo.findAll();

        stats.put("totalUsers", users.size());
        stats.put("totalAdmins", users.stream().filter(u -> u.getRole().name().equals("ADMIN")).count());
        stats.put("totalCustomers", users.stream().filter(u -> u.getRole().name().equals("CUSTOMER")).count());

        List<User> recentUsers = users.stream()
                .sorted(Comparator.comparing(User::getId).reversed())
                .limit(5)
                .collect(Collectors.toList());

        stats.put("recentUsers", recentUsers);

        return stats;
    }
}
