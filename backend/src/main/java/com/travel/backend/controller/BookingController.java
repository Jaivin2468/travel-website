package com.travel.backend.controller;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookings;

    @GetMapping
    public MyBookings mine(Authentication auth) {
        return bookings.mine(auth.getName());
    }

    // ---------- hotel ----------
    @PostMapping("/hotel")
    @ResponseStatus(HttpStatus.CREATED)
    public HotelBookingResponse bookHotel(Authentication auth, @Valid @RequestBody HotelBookingRequest r) {
        return bookings.bookHotel(auth.getName(), r);
    }

    @GetMapping("/hotel/{id}")
    public HotelBookingResponse getHotel(Authentication auth, @PathVariable Long id) {
        return bookings.getHotel(auth.getName(), id);
    }

    @GetMapping("/hotel/{id}/refund-preview")
    public RefundPreview hotelPreview(Authentication auth, @PathVariable Long id) {
        return bookings.hotelRefundPreview(auth.getName(), id);
    }

    @PostMapping("/hotel/{id}/cancel")
    public HotelBookingResponse cancelHotel(Authentication auth, @PathVariable Long id) {
        return bookings.cancelHotel(auth.getName(), id);
    }

    // ---------- cab ----------
    @PostMapping("/cab")
    @ResponseStatus(HttpStatus.CREATED)
    public CabBookingResponse bookCab(Authentication auth, @Valid @RequestBody CabBookingRequest r) {
        return bookings.bookCab(auth.getName(), r);
    }

    @GetMapping("/cab/{id}")
    public CabBookingResponse getCab(Authentication auth, @PathVariable Long id) {
        return bookings.getCab(auth.getName(), id);
    }

    @GetMapping("/cab/{id}/refund-preview")
    public RefundPreview cabPreview(Authentication auth, @PathVariable Long id) {
        return bookings.cabRefundPreview(auth.getName(), id);
    }

    @PostMapping("/cab/{id}/cancel")
    public CabBookingResponse cancelCab(Authentication auth, @PathVariable Long id) {
        return bookings.cancelCab(auth.getName(), id);
    }
}