package com.travel.backend.dto;

import com.travel.backend.dto.CatalogDtos.DestinationResponse;
import com.travel.backend.entity.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public final class TripDtos {
    private TripDtos() {
    }

    public record TripRequest(
            @NotNull Long destinationId, @NotNull LocalDate startDate, @NotNull LocalDate endDate,
            @Min(1) @Max(5) Integer heatTolerance, @Min(1) @Max(5) Integer coldTolerance,
            @Min(1) @Max(5) Integer humidityTolerance) {
    }

    public record Limits(int heatLimitC, int coldLimitC, int humidityLimit) {
    }

    public record DayWeather(
            LocalDate date, String source, double highC, double lowC, double feelsHighC, double feelsLowC,
            int humidity, int rainChance, int comfortScore, String comfortLabel) {
    }

    public record PlaceSuggestion(
            Long id, String name, PlaceCategory category, boolean indoor, TimeOfDay bestTime,
            TimeOfDay recommendedTime, int suitability, String verdict, String reason,
            int ticketPrice, double visitHours, Double latitude, Double longitude) {
    }

    public record PackingGuide(List<String> wear, List<String> carry, List<String> avoid) {
    }

    public record TripPlan(
            DestinationResponse destination, LocalDate startDate, LocalDate endDate, Limits limits,
            int overallScore, String overallLabel, List<DayWeather> days, List<PlaceSuggestion> places,
            PackingGuide packing, List<String> notes) {
    }

    public record MonthScore(int month, double highC, double lowC, int score, String label) {
    }

    public record PackingRuleRequest(
            Long destinationId, @NotNull PackingKind kind, @NotNull PackingMetric metric,
            Integer minValue, Integer maxValue, PlaceCategory placeCategory,
            @NotBlank @Size(max = 300) String text) {
    }

    public record PackingRuleResponse(
            Long id, Long destinationId, PackingKind kind, PackingMetric metric,
            Integer minValue, Integer maxValue, PlaceCategory placeCategory, String text) {
        public static PackingRuleResponse from(PackingRule r) {
            return new PackingRuleResponse(r.getId(),
                    r.getDestination() == null ? null : r.getDestination().getId(),
                    r.getKind(), r.getMetric(), r.getMinValue(), r.getMaxValue(),
                    r.getPlaceCategory(), r.getText());
        }
    }
}