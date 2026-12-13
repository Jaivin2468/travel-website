package com.travel.backend.repository;

import com.travel.backend.entity.BookingKind;
import com.travel.backend.entity.Payment;
import com.travel.backend.entity.PaymentStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByProviderOrderId(String providerOrderId);
    Optional<Payment> findTopByBookingKindAndBookingIdAndStatusOrderByIdDesc(
            BookingKind kind, Long bookingId, PaymentStatus status);
}