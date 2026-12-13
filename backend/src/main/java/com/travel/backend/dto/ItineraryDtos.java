package com.travel.backend.dto;

import com.travel.backend.dto.CatalogDtos.DestinationResponse;
import com.travel.backend.dto.TripDtos.DayWeather;
import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.entity.Pace;
import com.travel.backend.entity.PlaceCategory;
import com.travel.backend.entity.TimeOfDay;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public final class ItineraryDtos {
    private ItineraryDtos() {
    }

    public record ItineraryRequest(
            @NotNull Long destinationId, @NotNull LocalDate startDate, @NotNull LocalDate endDate,
            @NotNull Pace pace, boolean useWishlist) {
    }

    public record ItemCreateRequest(@NotNull Long placeId, @NotNull LocalDate date, @NotNull TimeOfDay slot) {
    }

    /** Every field is optional: send only what you want to change. */
    public record ItemUpdateRequest(LocalDate date, TimeOfDay slot, Long placeId) {
    }

    public record ItinerarySummary(
            Long id, String title, String destinationName, LocalDate startDate, LocalDate endDate,
            Pace pace, long itemCount) {
    }

    public record WeatherAlert(String type, String level, String message, String advice) {
    }

    public record IndoorOption(Long id, String name, double visitHours, int ticketPrice) {
    }

    public record ItemView(
            Long id, TimeOfDay slot, int position, Long placeId, String name, PlaceCategory category,
            boolean indoor, int ticketPrice, double visitHours, Double latitude, Double longitude,
            boolean weatherWarning, String warning) {
    }

    public record DayView(
            LocalDate date, DayWeather weather, List<WeatherAlert> alerts, List<IndoorOption> indoorOptions,
            List<ItemView> items, String stay, List<String> cabs) {
    }

    public record ItineraryResponse(
            Long id, String title, DestinationResponse destination, LocalDate startDate, LocalDate endDate,
            Pace pace, Limits limits, List<String> notes, List<DayView> days, int alertCount) {
    }
}