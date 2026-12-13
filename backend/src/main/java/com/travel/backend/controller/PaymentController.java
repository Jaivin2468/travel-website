package com.travel.backend.controller;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService payments;

    @PostMapping("/order")
    public PaymentOrderResponse order(Authentication auth, @Valid @RequestBody PaymentOrderRequest r) {
        return payments.createOrder(auth.getName(), r);
    }

    @PostMapping("/verify")
    public PaymentResult verify(Authentication auth, @Valid @RequestBody PaymentVerifyRequest r) {
        return payments.verify(auth.getName(), r);
    }
}