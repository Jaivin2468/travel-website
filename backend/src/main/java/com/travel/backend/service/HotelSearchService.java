package com.travel.backend.service;

import com.travel.backend.dto.CatalogDtos.HotelResponse;
import com.travel.backend.dto.CatalogDtos.RoomResponse;
import com.travel.backend.dto.ExploreDtos.HotelCompare;
import com.travel.backend.entity.Destination;
import com.travel.backend.entity.Hotel;
import com.travel.backend.repository.HotelRepository;
import com.travel.backend.repository.RoomRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class HotelSearchService {
    private final HotelRepository hotels;
    private final RoomRepository rooms;

    @Transactional(readOnly = true)
    public List<HotelResponse> search(Long destinationId, Integer minStars, Double minRating,
                                      Integer maxPrice, String amenities, String sort) {
        Set<String> required = new HashSet<>();
        if (amenities != null) {
            for (String a : amenities.split(",")) {
                if (!a.isBlank()) required.add(a.trim().toLowerCase());
            }
        }

        List<Hotel> all = destinationId == null ? hotels.findAll() : hotels.findByDestinationId(destinationId);
        List<HotelResponse> result = new ArrayList<>();
        for (Hotel h : all) {
            if (minStars != null && h.getStars() < minStars) continue;
            if (minRating != null && h.getRating() < minRating) continue;
            Integer price = rooms.minPrice(h.getId());
            if (maxPrice != null && (price == null || price > maxPrice)) continue;
            if (!required.isEmpty() && !amenitySet(h.getAmenities()).containsAll(required)) continue;
            result.add(HotelResponse.from(h, price));
        }
        result.sort(comparator(sort));
        return result;
    }

    @Transactional(readOnly = true)
    public List<HotelCompare> compare(List<Long> ids) {
        if (ids == null || ids.size() < 2 || ids.size() > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 2 or 3 hotels to compare");
        }
        List<HotelCompare> result = new ArrayList<>();
        for (Long id : ids) {
            Hotel h = hotels.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hotel not found"));
            List<RoomResponse> roomList = rooms.findByHotelId(id).stream().map(RoomResponse::from).toList();
            result.add(new HotelCompare(HotelResponse.from(h, rooms.minPrice(id)), roomList, distanceFromCentre(h)));
        }
        return result;
    }

    private static Set<String> amenitySet(String amenities) {
        Set<String> set = new HashSet<>();
        if (amenities != null) {
            for (String a : amenities.split(",")) {
                if (!a.isBlank()) set.add(a.trim().toLowerCase());
            }
        }
        return set;
    }

    private static Comparator<HotelResponse> comparator(String sort) {
        Comparator<HotelResponse> byName = Comparator.comparing(HotelResponse::name);
        return switch (sort == null ? "" : sort) {
            case "price_asc" -> Comparator.comparing(HotelResponse::startingPrice,
                    Comparator.nullsLast(Comparator.<Integer>naturalOrder())).thenComparing(byName);
            case "price_desc" -> Comparator.comparing(HotelResponse::startingPrice,
                    Comparator.nullsLast(Comparator.<Integer>reverseOrder())).thenComparing(byName);
            case "rating" -> Comparator.comparingDouble(HotelResponse::rating).reversed().thenComparing(byName);
            case "stars" -> Comparator.comparingInt(HotelResponse::stars).reversed().thenComparing(byName);
            default -> byName;
        };
    }

    /** Straight-line distance in km from the middle of the destination (haversine formula). */
    private static Double distanceFromCentre(Hotel h) {
        Destination d = h.getDestination();
        if (h.getLatitude() == null || h.getLongitude() == null
                || d.getLatitude() == null || d.getLongitude() == null) {
            return null;
        }
        double dLat = Math.toRadians(d.getLatitude() - h.getLatitude());
        double dLon = Math.toRadians(d.getLongitude() - h.getLongitude());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(h.getLatitude())) * Math.cos(Math.toRadians(d.getLatitude()))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double km = 2 * 6371 * Math.asin(Math.sqrt(a));
        return Math.round(km * 10) / 10.0;
    }
}