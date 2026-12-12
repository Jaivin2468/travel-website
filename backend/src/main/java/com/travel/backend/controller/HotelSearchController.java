package com.travel.backend.controller;

import com.travel.backend.dto.CatalogDtos.HotelResponse;
import com.travel.backend.dto.ExploreDtos.HotelCompare;
import com.travel.backend.service.HotelSearchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelSearchController {
    private final HotelSearchService hotelSearch;

    @GetMapping("/search")
    public List<HotelResponse> search(@RequestParam(required = false) Long destinationId,
                                      @RequestParam(required = false) Integer minStars,
                                      @RequestParam(required = false) Double minRating,
                                      @RequestParam(required = false) Integer maxPrice,
                                      @RequestParam(required = false) String amenities,
                                      @RequestParam(required = false) String sort) {
        return hotelSearch.search(destinationId, minStars, minRating, maxPrice, amenities, sort);
    }

    @GetMapping("/compare")
    public List<HotelCompare> compare(@RequestParam List<Long> ids) {
        return hotelSearch.compare(ids);
    }
}