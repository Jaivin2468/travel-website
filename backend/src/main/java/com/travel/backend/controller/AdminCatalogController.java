package com.travel.backend.controller;

import com.travel.backend.dto.CatalogDtos.*;
import com.travel.backend.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCatalogController {
    private final CatalogService catalog;

    // destinations
    @PostMapping("/destinations")
    @ResponseStatus(HttpStatus.CREATED)
    public DestinationResponse createDestination(@Valid @RequestBody DestinationRequest r) {
        return catalog.createDestination(r);
    }

    @PutMapping("/destinations/{id}")
    public DestinationResponse updateDestination(@PathVariable Long id, @Valid @RequestBody DestinationRequest r) {
        return catalog.updateDestination(id, r);
    }

    @DeleteMapping("/destinations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDestination(@PathVariable Long id) {
        catalog.deleteDestination(id);
    }

    // climate
    @PostMapping("/destinations/{id}/climate")
    @ResponseStatus(HttpStatus.CREATED)
    public ClimateResponse saveClimate(@PathVariable Long id, @Valid @RequestBody ClimateRequest r) {
        return catalog.saveClimate(id, r);
    }

    @DeleteMapping("/climate/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClimate(@PathVariable Long id) {
        catalog.deleteClimate(id);
    }

    // places
    @PostMapping("/places")
    @ResponseStatus(HttpStatus.CREATED)
    public PlaceResponse createPlace(@Valid @RequestBody PlaceRequest r) {
        return catalog.createPlace(r);
    }

    @PutMapping("/places/{id}")
    public PlaceResponse updatePlace(@PathVariable Long id, @Valid @RequestBody PlaceRequest r) {
        return catalog.updatePlace(id, r);
    }

    @DeleteMapping("/places/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlace(@PathVariable Long id) {
        catalog.deletePlace(id);
    }

    // hotels
    @PostMapping("/hotels")
    @ResponseStatus(HttpStatus.CREATED)
    public HotelResponse createHotel(@Valid @RequestBody HotelRequest r) {
        return catalog.createHotel(r);
    }

    @PutMapping("/hotels/{id}")
    public HotelResponse updateHotel(@PathVariable Long id, @Valid @RequestBody HotelRequest r) {
        return catalog.updateHotel(id, r);
    }

    @DeleteMapping("/hotels/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHotel(@PathVariable Long id) {
        catalog.deleteHotel(id);
    }

    // rooms
    @PostMapping("/hotels/{id}/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest r) {
        return catalog.createRoom(id, r);
    }

    @PutMapping("/rooms/{id}")
    public RoomResponse updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest r) {
        return catalog.updateRoom(id, r);
    }

    @DeleteMapping("/rooms/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Long id) {
        catalog.deleteRoom(id);
    }
}