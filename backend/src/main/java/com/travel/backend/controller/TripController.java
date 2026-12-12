package com.travel.backend.controller;

import com.travel.backend.dto.TripDtos.*;
import com.travel.backend.service.TripService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {
    private final TripService trips;

    @PostMapping("/plan")
    public TripPlan plan(Authentication auth, @Valid @RequestBody TripRequest request) {
        return trips.plan(auth.getName(), request);
    }

    @GetMapping("/best-months")
    public List<MonthScore> bestMonths(Authentication auth,
                                       @RequestParam Long destinationId,
                                       @RequestParam(required = false) Integer heat,
                                       @RequestParam(required = false) Integer cold,
                                       @RequestParam(required = false) Integer humidity) {
        return trips.bestMonths(auth.getName(), destinationId, heat, cold, humidity);
    }
}