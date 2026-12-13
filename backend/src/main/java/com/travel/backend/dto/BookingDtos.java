package com.travel.backend.dto;

import com.travel.backend.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class BookingDtos {
    private BookingDtos() {
    }

    // ---------- hotel bookings ----------
    public record HotelBookingRequest(
            @NotNull Long roomId, @NotNull LocalDate checkIn, @NotNull LocalDate checkOut,
            @Min(1) int guests, @Min(1) @Max(5) int rooms) {
    }

    public record HotelBookingResponse(
            Long id, String reference, String userEmail, Long hotelId, String hotelName, String destinationName,
            String roomType, LocalDate checkIn, LocalDate checkOut, int nights, int guests, int roomsBooked,
            int pricePerNight, int totalAmount, int freeCancellationHours, BookingStatus status,
            LocalDateTime createdAt, Integer refundAmount) {
        public static HotelBookingResponse from(HotelBooking b) {
            return new HotelBookingResponse(b.getId(), b.getReference(), b.getUser().getEmail(), b.getHotelId(),
                    b.getHotelName(), b.getDestinationName(), b.getRoomType(), b.getCheckIn(), b.getCheckOut(),
                    b.getNights(), b.getGuests(), b.getRoomsBooked(), b.getPricePerNight(), b.getTotalAmount(),
                    b.getFreeCancellationHours(), b.getStatus(), b.getCreatedAt(), b.getRefundAmount());
        }
    }

    // ---------- cab bookings ----------
    public record LocationRef(@NotBlank String kind, @NotNull Long id) {
    }

    public record CabQuoteRequest(
            @NotNull Long destinationId, @NotNull @Valid LocationRef pickup,
            @NotNull @Valid LocationRef drop, @NotNull Long cabRateId) {
    }

    public record CabQuote(double distanceKm, int fare, String pickupName, String dropName, String cabType, int capacity) {
    }

    public record CabBookingRequest(
            @NotNull Long destinationId, @NotNull @Valid LocationRef pickup, @NotNull @Valid LocationRef drop,
            @NotNull Long cabRateId, @NotNull LocalDateTime pickupTime, @Min(1) int passengers) {
    }

    public record CabBookingResponse(
            Long id, String reference, String userEmail, Long destinationId, String destinationName,
            String pickupName, String dropName, LocalDateTime pickupTime, String cabType, int passengers,
            double distanceKm, int totalAmount, BookingStatus status, LocalDateTime createdAt, Integer refundAmount) {
        public static CabBookingResponse from(CabBooking b) {
            return new CabBookingResponse(b.getId(), b.getReference(), b.getUser().getEmail(), b.getDestinationId(),
                    b.getDestinationName(), b.getPickupName(), b.getDropName(), b.getPickupTime(), b.getCabType(),
                    b.getPassengers(), b.getDistanceKm(), b.getTotalAmount(), b.getStatus(), b.getCreatedAt(),
                    b.getRefundAmount());
        }
    }

    public record CabPoint(String kind, Long id, String name) {
    }

    // ---------- shared ----------
    public record MyBookings(List<HotelBookingResponse> hotels, List<CabBookingResponse> cabs) {
    }

    public record RefundPreview(int refundAmount, int totalAmount, String message) {
    }

    // ---------- admin: cab rates and locations ----------
    public record CabRateRequest(@NotBlank String name, @Min(1) int capacity, @Min(0) int baseFare, @Min(0) int perKm) {
    }

    public record CabRateResponse(Long id, String name, int capacity, int baseFare, int perKm) {
        public static CabRateResponse from(CabRate r) {
            return new CabRateResponse(r.getId(), r.getName(), r.getCapacity(), r.getBaseFare(), r.getPerKm());
        }
    }

    public record CabLocationRequest(
            @NotNull Long destinationId, @NotBlank String name, @NotNull Double latitude, @NotNull Double longitude) {
    }

    public record CabLocationResponse(Long id, Long destinationId, String name, double latitude, double longitude) {
        public static CabLocationResponse from(CabLocation l) {
            return new CabLocationResponse(l.getId(), l.getDestinationId(), l.getName(), l.getLatitude(), l.getLongitude());
        }
    }

    // ---------- payments ----------
    public record PaymentOrderRequest(@NotNull BookingKind kind, @NotNull Long bookingId) {
    }

    public record PaymentOrderResponse(
            String mode, String orderId, int amountPaise, String currency, String keyId, String description) {
    }

    public record PaymentVerifyRequest(@NotBlank String orderId, @NotBlank String paymentId, @NotBlank String signature) {
    }

    public record PaymentResult(boolean success, BookingKind kind, Long bookingId, String message) {
    }
}