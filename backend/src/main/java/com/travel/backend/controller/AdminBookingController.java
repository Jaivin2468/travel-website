package com.travel.backend.controller;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.service.BookingService;
import com.travel.backend.service.CabService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminBookingController {
    private final BookingService bookings;
    private final CabService cabs;

    @GetMapping("/bookings")
    public MyBookings allBookings() {
        return bookings.all();
    }

    // ---------- cab rates ----------
    @GetMapping("/cab-rates")
    public List<CabRateResponse> rates() {
        return cabs.listRates();
    }

    @PostMapping("/cab-rates")
    @ResponseStatus(HttpStatus.CREATED)
    public CabRateResponse createRate(@Valid @RequestBody CabRateRequest r) {
        return cabs.createRate(r);
    }

    @PutMapping("/cab-rates/{id}")
    public CabRateResponse updateRate(@PathVariable Long id, @Valid @RequestBody CabRateRequest r) {
        return cabs.updateRate(id, r);
    }

    @DeleteMapping("/cab-rates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRate(@PathVariable Long id) {
        cabs.deleteRate(id);
    }

    // ---------- cab locations ----------
    @GetMapping("/cab-locations")
    public List<CabLocationResponse> locations() {
        return cabs.listLocations();
    }

    @PostMapping("/cab-locations")
    @ResponseStatus(HttpStatus.CREATED)
    public CabLocationResponse createLocation(@Valid @RequestBody CabLocationRequest r) {
        return cabs.createLocation(r);
    }

    @PutMapping("/cab-locations/{id}")
    public CabLocationResponse updateLocation(@PathVariable Long id, @Valid @RequestBody CabLocationRequest r) {
        return cabs.updateLocation(id, r);
    }

    @DeleteMapping("/cab-locations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLocation(@PathVariable Long id) {
        cabs.deleteLocation(id);
    }
}