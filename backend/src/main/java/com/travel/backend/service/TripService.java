package com.travel.backend.service;

import com.travel.backend.dto.CatalogDtos.DestinationResponse;
import com.travel.backend.dto.TripDtos.*;
import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TripService {
    private static final int FORECAST_DAYS = 15;   // today and the next 14 days
    private static final int MAX_TRIP_DAYS = 14;

    private final UserRepository users;
    private final DestinationRepository destinations;
    private final ClimateRepository climates;
    private final PlaceRepository places;
    private final WeatherService weather;
    private final PackingService packing;

    @Transactional(readOnly = true)
    public TripPlan plan(String email, TripRequest r) {
        User user = findUser(email);
        Destination dest = findDestination(r.destinationId());
        LocalDate today = LocalDate.now();
        if (r.endDate().isBefore(r.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be on or after the start date");
        }
        if (r.startDate().isBefore(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date cannot be in the past");
        }
        if (ChronoUnit.DAYS.between(r.startDate(), r.endDate()) + 1 > MAX_TRIP_DAYS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please plan up to " + MAX_TRIP_DAYS + " days at a time");
        }

        Limits limits = ComfortCalculator.limits(
                pick(r.heatTolerance(), user.getHeatTolerance()),
                pick(r.coldTolerance(), user.getColdTolerance()),
                pick(r.humidityTolerance(), user.getHumidityTolerance()));

        List<String> notes = new ArrayList<>();
        List<RawDay> days = buildDays(dest, r.startDate(), r.endDate(), today, notes);

        List<DayWeather> dayDtos = days.stream().map(d -> {
            int score = ComfortCalculator.dayScore(d, limits);
            return new DayWeather(d.date(), d.source(), d.highC(), d.lowC(), d.feelsHighC(), d.feelsLowC(),
                    d.humidity(), d.rainChance(), score, ComfortCalculator.scoreLabel(score));
        }).toList();

        int overall = (int) Math.round(dayDtos.stream().mapToInt(DayWeather::comfortScore).average().orElse(0));

        List<Place> placeList = places.findByDestinationId(dest.getId());
        List<PlaceSuggestion> suggestions = placeList.stream()
                .map(p -> ComfortCalculator.suggest(p, days, limits))
                .sorted(Comparator.comparingInt(PlaceSuggestion::suitability).reversed()
                        .thenComparing(PlaceSuggestion::name))
                .toList();

        Set<PlaceCategory> categories = placeList.stream().map(Place::getCategory).collect(Collectors.toSet());
        PackingGuide guide = packing.buildGuide(dest.getId(), days, categories);

        return new TripPlan(DestinationResponse.from(dest), r.startDate(), r.endDate(), limits, overall,
                ComfortCalculator.scoreLabel(overall), dayDtos, suggestions, guide, notes);
    }

    @Transactional(readOnly = true)
    public List<MonthScore> bestMonths(String email, Long destinationId, Integer heat, Integer cold, Integer humidity) {
        User user = findUser(email);
        findDestination(destinationId);
        Limits limits = ComfortCalculator.limits(
                pick(heat, user.getHeatTolerance()),
                pick(cold, user.getColdTolerance()),
                pick(humidity, user.getHumidityTolerance()));
        return climates.findByDestinationIdOrderByMonth(destinationId).stream().map(c -> {
            RawDay d = ComfortCalculator.fromClimate(LocalDate.of(2000, c.getMonth(), 15), c);
            int score = ComfortCalculator.dayScore(d, limits);
            return new MonthScore(c.getMonth(), c.getAvgHighC(), c.getAvgLowC(), score, ComfortCalculator.scoreLabel(score));
        }).toList();
    }

    public List<RawDay> buildDays(Destination dest, LocalDate start, LocalDate end, LocalDate today, List<String> notes) {
        LocalDate lastForecastDay = today.plusDays(FORECAST_DAYS - 1);
        LocalDate forecastStart = start.isBefore(today) ? today : start;
        LocalDate forecastEnd = end.isAfter(lastForecastDay) ? lastForecastDay : end;

        Map<LocalDate, RawDay> live = Map.of();
        boolean forecastFailed = false;
        if (dest.getLatitude() != null && dest.getLongitude() != null && !forecastStart.isAfter(forecastEnd)) {
            live = weather.fetchDaily(dest.getLatitude(), dest.getLongitude(), forecastStart, forecastEnd);
            forecastFailed = live.isEmpty();
        }

        Map<Integer, DestinationClimate> byMonth = climates.findByDestinationIdOrderByMonth(dest.getId()).stream()
                .collect(Collectors.toMap(DestinationClimate::getMonth, c -> c));

        List<RawDay> days = new ArrayList<>();
        boolean usedAverage = false;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            RawDay day = live.get(d);
            if (day == null) {
                DestinationClimate c = byMonth.get(d.getMonthValue());
                if (c == null) {
                    throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                            "No weather data for this destination and month. Ask the admin to add climate averages.");
                }
                day = ComfortCalculator.fromClimate(d, c);
                usedAverage = true;
            }
            days.add(day);
        }
        if (forecastFailed) {
            notes.add("The live forecast could not be loaded, so average weather for the month was used.");
        } else if (usedAverage) {
            notes.add("Days marked Typical use average weather for the month, because the live forecast only covers about two weeks ahead.");
        }
        return days;
    }

    private static int pick(Integer override, int fallback) {
        int value = override != null ? override : fallback;
        return Math.max(1, Math.min(5, value));
    }

    private User findUser(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Destination findDestination(Long id) {
        return destinations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found"));
    }
}