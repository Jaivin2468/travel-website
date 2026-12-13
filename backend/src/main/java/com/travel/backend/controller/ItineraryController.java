package com.travel.backend.controller;

import com.travel.backend.dto.ItineraryDtos.*;
import com.travel.backend.service.ItineraryService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/itineraries")
@RequiredArgsConstructor
public class ItineraryController {
    private final ItineraryService service;

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public ItineraryResponse generate(Authentication auth, @Valid @RequestBody ItineraryRequest r) {
        return service.generate(auth.getName(), r);
    }

    @GetMapping
    public List<ItinerarySummary> list(Authentication auth) {
        return service.list(auth.getName());
    }

    @GetMapping("/{id}")
    public ItineraryResponse get(Authentication auth, @PathVariable Long id) {
        return service.get(auth.getName(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) {
        service.delete(auth.getName(), id);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ItineraryResponse addItem(Authentication auth, @PathVariable Long id, @Valid @RequestBody ItemCreateRequest r) {
        return service.addItem(auth.getName(), id, r);
    }

    @PutMapping("/{id}/items/{itemId}")
    public ItineraryResponse updateItem(Authentication auth, @PathVariable Long id, @PathVariable Long itemId,
                                        @RequestBody ItemUpdateRequest r) {
        return service.updateItem(auth.getName(), id, itemId, r);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ItineraryResponse removeItem(Authentication auth, @PathVariable Long id, @PathVariable Long itemId) {
        return service.removeItem(auth.getName(), id, itemId);
    }
}