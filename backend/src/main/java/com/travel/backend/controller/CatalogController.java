package com.travel.backend.controller;

import com.travel.backend.dto.CatalogDtos.*;
import com.travel.backend.entity.PlaceCategory;
import com.travel.backend.service.CatalogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService catalog;

    @GetMapping("/destinations")
    public List<DestinationResponse> destinations() {
        return catalog.listDestinations();
    }

    @GetMapping("/destinations/{id}")
    public DestinationResponse destination(@PathVariable Long id) {
        return catalog.getDestination(id);
    }

    @GetMapping("/destinations/{id}/climate")
    public List<ClimateResponse> climate(@PathVariable Long id) {
        return catalog.listClimate(id);
    }

    @GetMapping("/places")
    public List<PlaceResponse> places(@RequestParam(required = false) Long destinationId,
                                      @RequestParam(required = false) Boolean indoor,
                                      @RequestParam(required = false) PlaceCategory category) {
        return catalog.listPlaces(destinationId, indoor, category);
    }

    @GetMapping("/hotels")
    public List<HotelResponse> hotels(@RequestParam(required = false) Long destinationId) {
        return catalog.listHotels(destinationId);
    }

    @GetMapping("/hotels/{id}")
    public HotelResponse hotel(@PathVariable Long id) {
        return catalog.getHotel(id);
    }

    @GetMapping("/hotels/{id}/rooms")
    public List<RoomResponse> rooms(@PathVariable Long id) {
        return catalog.listRooms(id);
    }
}