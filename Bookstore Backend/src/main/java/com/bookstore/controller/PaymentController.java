package com.bookstore.controller;

import com.bookstore.service.StripeService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin("*")
public class PaymentController {

    @Autowired
    private StripeService stripeService;

    @PostMapping("/create-checkout-session")
    public String createCheckoutSession(@RequestParam String productName,
                                        @RequestParam long amount,
                                        @RequestParam String email) {
        try {
            return stripeService.createCheckoutSession(
                productName,
                amount,
                email,
                "http://localhost:4200/success",
                "http://localhost:4200/cancel"
            );
        } catch (StripeException e) {
            return "Error: " + e.getMessage();
        }
    }

}
