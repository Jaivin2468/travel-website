package com.travel.backend.dto;

import com.travel.backend.entity.*;
import jakarta.validation.constraints.*;

public final class CatalogDtos {
    private CatalogDtos() {
    }

    public record DestinationRequest(
            @NotBlank String name, @NotBlank String country, String description,
            Double latitude, Double longitude, String currencyCode) {
    }

    public record DestinationResponse(
            Long id, String name, String country, String description,
            Double latitude, Double longitude, String currencyCode) {
        public static DestinationResponse from(Destination d) {
            return new DestinationResponse(d.getId(), d.getName(), d.getCountry(), d.getDescription(),
                    d.getLatitude(), d.getLongitude(), d.getCurrencyCode());
        }
    }

    public record ClimateRequest(
            @Min(1) @Max(12) int month, double avgHighC, double avgLowC,
            @Min(0) @Max(100) int avgHumidity) {
    }

    public record ClimateResponse(Long id, int month, double avgHighC, double avgLowC, int avgHumidity) {
        public static ClimateResponse from(DestinationClimate c) {
            return new ClimateResponse(c.getId(), c.getMonth(), c.getAvgHighC(), c.getAvgLowC(), c.getAvgHumidity());
        }
    }

    public record PlaceRequest(
            @NotNull Long destinationId, @NotBlank String name, @NotNull PlaceCategory category,
            boolean indoor, @NotNull TimeOfDay bestTime, String description,
            @Min(0) int ticketPrice, @Positive double visitHours, Double latitude, Double longitude) {
    }

    public record PlaceResponse(
            Long id, Long destinationId, String name, PlaceCategory category, boolean indoor,
            TimeOfDay bestTime, String description, int ticketPrice, double visitHours,
            Double latitude, Double longitude) {
        public static PlaceResponse from(Place p) {
            return new PlaceResponse(p.getId(), p.getDestination().getId(), p.getName(), p.getCategory(),
                    p.isIndoor(), p.getBestTime(), p.getDescription(), p.getTicketPrice(),
                    p.getVisitHours(), p.getLatitude(), p.getLongitude());
        }
    }

    public record HotelRequest(
            @NotNull Long destinationId, @NotBlank String name, String address,
            @Min(1) @Max(5) int stars, @DecimalMin("0") @DecimalMax("5") double rating,
            String description, String amenities, @Min(0) int freeCancellationHours,
            Double latitude, Double longitude) {
    }

    public record HotelResponse(
            Long id, Long destinationId, String name, String address, int stars, double rating,
            String description, String amenities, int freeCancellationHours,
            Double latitude, Double longitude, Integer startingPrice) {
        public static HotelResponse from(Hotel h, Integer startingPrice) {
            return new HotelResponse(h.getId(), h.getDestination().getId(), h.getName(), h.getAddress(),
                    h.getStars(), h.getRating(), h.getDescription(), h.getAmenities(),
                    h.getFreeCancellationHours(), h.getLatitude(), h.getLongitude(), startingPrice);
        }
    }

    public record RoomRequest(
            @NotBlank String roomType, @Min(1) int capacity,
            @Min(0) int pricePerNight, @Min(0) int totalRooms) {
    }

    public record RoomResponse(Long id, Long hotelId, String roomType, int capacity, int pricePerNight, int totalRooms) {
        public static RoomResponse from(Room r) {
            return new RoomResponse(r.getId(), r.getHotel().getId(), r.getRoomType(),
                    r.getCapacity(), r.getPricePerNight(), r.getTotalRooms());
        }
    }
}