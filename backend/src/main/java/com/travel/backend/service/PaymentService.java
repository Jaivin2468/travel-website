package com.travel.backend.service;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
public class PaymentService {
    private static final int HOTEL_HOLD_MINUTES = 15;

    private final PaymentRepository payments;
    private final HotelBookingRepository hotelBookings;
    private final CabBookingRepository cabBookings;
    private final UserRepository users;
    private final String keyId;
    private final String keySecret;
    private final RestClient client = RestClient.create("https://api.razorpay.com");

    public PaymentService(PaymentRepository payments, HotelBookingRepository hotelBookings,
                          CabBookingRepository cabBookings, UserRepository users,
                          @Value("${app.razorpay.key-id:}") String keyId,
                          @Value("${app.razorpay.key-secret:}") String keySecret) {
        this.payments = payments;
        this.hotelBookings = hotelBookings;
        this.cabBookings = cabBookings;
        this.users = users;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    private boolean razorpayEnabled() {
        return !keyId.isBlank() && !keySecret.isBlank();
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
    }

    // ---------- step 1: create the order ----------
    @Transactional
    public PaymentOrderResponse createOrder(String email, PaymentOrderRequest r) {
        User u = user(email);
        int amount;
        String description;
        String reference;

        if (r.kind() == BookingKind.HOTEL) {
            HotelBooking b = hotelBookings.findByIdAndUserId(r.bookingId(), u.getId()).orElseThrow(PaymentService::notFound);
            if (b.getStatus() != BookingStatus.PENDING_PAYMENT) throw bad("This booking is not waiting for payment");
            if (b.getCreatedAt().isBefore(LocalDateTime.now().minusMinutes(HOTEL_HOLD_MINUTES))) {
                throw bad("This booking expired because it was not paid in time. Please book again.");
            }
            amount = b.getTotalAmount();
            description = b.getHotelName() + " stay";
            reference = b.getReference();
        } else {
            CabBooking b = cabBookings.findByIdAndUserId(r.bookingId(), u.getId()).orElseThrow(PaymentService::notFound);
            if (b.getStatus() != BookingStatus.PENDING_PAYMENT) throw bad("This booking is not waiting for payment");
            amount = b.getTotalAmount();
            description = "Cab: " + b.getPickupName() + " to " + b.getDropName();
            reference = b.getReference();
        }

        String provider;
        String orderId;
        if (razorpayEnabled()) {
            provider = "RAZORPAY";
            orderId = createRazorpayOrder(amount, reference);
        } else {
            provider = "MOCK";
            orderId = "mock_order_" + UUID.randomUUID().toString().substring(0, 8);
        }

        Payment p = new Payment();
        p.setUserId(u.getId());
        p.setBookingKind(r.kind());
        p.setBookingId(r.bookingId());
        p.setAmount(amount);
        p.setProvider(provider);
        p.setProviderOrderId(orderId);
        payments.save(p);

        return new PaymentOrderResponse(provider, orderId, amount * 100, "INR",
                razorpayEnabled() ? keyId : "demo", description);
    }

    private String createRazorpayOrder(int amountInr, String reference) {
        try {
            Map<String, Object> body = Map.of("amount", amountInr * 100, "currency", "INR", "receipt", reference);
            Map<String, Object> response = client.post().uri("/v1/orders")
                    .headers(h -> h.setBasicAuth(keyId, keySecret))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });
            return (String) response.get("id");
        } catch (RestClientException e) {
            log.warn("Razorpay order failed: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The payment gateway could not be reached. Please try again.");
        }
    }

    // ---------- step 2: verify the payment ----------
    @Transactional
    public PaymentResult verify(String email, PaymentVerifyRequest r) {
        User u = user(email);
        Payment p = payments.findByProviderOrderId(r.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        if (!p.getUserId().equals(u.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This payment belongs to another account");
        }
        if (p.getStatus() == PaymentStatus.PAID) {
            return new PaymentResult(true, p.getBookingKind(), p.getBookingId(), "Payment already confirmed.");
        }

        boolean valid;
        if ("RAZORPAY".equals(p.getProvider())) {
            String expected = hmacHex(keySecret, p.getProviderOrderId() + "|" + r.paymentId());
            valid = MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    r.signature().getBytes(StandardCharsets.UTF_8));
        } else {
            valid = "mock_signature".equals(r.signature());
        }
        if (!valid) throw bad("The payment could not be verified");

        p.setProviderPaymentId(r.paymentId());
        p.setStatus(PaymentStatus.PAID);
        p.setPaidAt(LocalDateTime.now());
        payments.save(p);

        if (p.getBookingKind() == BookingKind.HOTEL) {
            HotelBooking b = hotelBookings.findById(p.getBookingId()).orElseThrow(PaymentService::notFound);
            b.setStatus(BookingStatus.CONFIRMED);
            hotelBookings.save(b);
        } else {
            CabBooking b = cabBookings.findById(p.getBookingId()).orElseThrow(PaymentService::notFound);
            b.setStatus(BookingStatus.CONFIRMED);
            cabBookings.save(b);
        }
        return new PaymentResult(true, p.getBookingKind(), p.getBookingId(), "Payment successful. Your booking is confirmed.");
    }

    // ---------- refunds (called when a booking is cancelled) ----------
    @Transactional
    public void refund(BookingKind kind, Long bookingId, int amountInr) {
        if (amountInr <= 0) return;
        Payment p = payments.findTopByBookingKindAndBookingIdAndStatusOrderByIdDesc(kind, bookingId, PaymentStatus.PAID)
                .orElse(null);
        if (p == null) return;

        if ("RAZORPAY".equals(p.getProvider())) {
            try {
                client.post().uri("/v1/payments/" + p.getProviderPaymentId() + "/refund")
                        .headers(h -> h.setBasicAuth(keyId, keySecret))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("amount", amountInr * 100))
                        .retrieve()
                        .toBodilessEntity();
                p.setStatus(PaymentStatus.REFUNDED);
            } catch (RestClientException e) {
                log.warn("Razorpay refund failed: {}", e.getMessage());
                p.setStatus(PaymentStatus.REFUND_PENDING);
            }
        } else {
            p.setStatus(PaymentStatus.REFUNDED);
        }
        p.setRefundedAmount(amountInr);
        payments.save(p);
    }

    private static String hmacHex(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Could not compute the payment signature", e);
        }
    }

    private User user(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }
}