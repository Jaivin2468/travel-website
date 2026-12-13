package com.travel.backend.controller;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.service.CabService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cabs")
@RequiredArgsConstructor
public class CabController {
    private final CabService cabs;

    @GetMapping("/rates")
    public List<CabRateResponse> rates() {
        return cabs.listRates();
    }

    @GetMapping("/points")
    public List<CabPoint> points(@RequestParam Long destinationId) {
        return cabs.points(destinationId);
    }

    @PostMapping("/quote")
    public CabQuote quote(@Valid @RequestBody CabQuoteRequest r) {
        return cabs.quote(r.destinationId(), r.pickup(), r.drop(), r.cabRateId());
    }
}