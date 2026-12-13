package com.travel.backend.service;

import static com.travel.backend.entity.BookingStatus.PENDING_PAYMENT;

import com.travel.backend.entity.CabBooking;
import com.travel.backend.entity.HotelBooking;
import java.time.LocalDateTime;

public final class RefundPolicy {
    private RefundPolicy() {
    }

    public record Outcome(int amount, String message) {
    }

    public static Outcome hotel(HotelBooking b, LocalDateTime now) {
        if (b.getStatus() == PENDING_PAYMENT) {
            return new Outcome(0, "This booking is not paid yet, so nothing will be charged or refunded.");
        }
        LocalDateTime checkInTime = b.getCheckIn().atTime(14, 0);
        int hours = b.getFreeCancellationHours();
        int firstNight = b.getPricePerNight() * b.getRoomsBooked();

        if (hours > 0 && !now.isAfter(checkInTime.minusHours(hours))) {
            return new Outcome(b.getTotalAmount(), "Free cancellation applies, so you get a full refund.");
        }
        if (now.isBefore(checkInTime)) {
            String why = hours > 0 ? "The free cancellation period is over." : "This hotel offers no free cancellation.";
            return new Outcome(Math.max(0, b.getTotalAmount() - firstNight),
                    why + " The first night is charged and the rest is refunded.");
        }
        return new Outcome(0, "The stay has already started, so no refund is available.");
    }

    public static Outcome cab(CabBooking b, LocalDateTime now) {
        if (b.getStatus() == PENDING_PAYMENT) {
            return new Outcome(0, "This booking is not paid yet, so nothing will be charged or refunded.");
        }
        LocalDateTime pickup = b.getPickupTime();
        if (!now.isAfter(pickup.minusHours(2))) {
            return new Outcome(b.getTotalAmount(), "Cancelling at least 2 hours before pickup gives a full refund.");
        }
        if (now.isBefore(pickup)) {
            return new Outcome(b.getTotalAmount() / 2, "Cancelling less than 2 hours before pickup gives a half refund.");
        }
        return new Outcome(0, "The pickup time has passed, so no refund is available.");
    }
}
