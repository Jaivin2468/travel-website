package com.travel.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.entity.Pace;
import com.travel.backend.entity.Place;
import com.travel.backend.entity.PlaceCategory;
import com.travel.backend.entity.TimeOfDay;
import com.travel.backend.service.ComfortCalculator.RawDay;
import com.travel.backend.service.ItineraryPlanner.Assignment;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ItineraryPlannerTest {
    private static final LocalDate DAY = LocalDate.of(2027, 1, 10);

    private static Place place(long id, String name, PlaceCategory category, boolean indoor, TimeOfDay best) {
        Place p = new Place();
        p.setId(id);
        p.setName(name);
        p.setCategory(category);
        p.setIndoor(indoor);
        p.setBestTime(best);
        p.setVisitHours(2.0);
        return p;
    }

    private final List<Place> places = List.of(
            place(1, "Beach", PlaceCategory.BEACH, false, TimeOfDay.MORNING),
            place(2, "Mall", PlaceCategory.MALL, true, TimeOfDay.AFTERNOON),
            place(3, "Park", PlaceCategory.PARK, false, TimeOfDay.EVENING));

    @Test
    void aMildDayIsFilledAndNoPlaceRepeats() {
        RawDay mild = new RawDay(DAY, "FORECAST", 24, 14, 24, 14, 50, 0);
        Limits limits = ComfortCalculator.limits(3, 3, 3);

        List<Assignment> result = ItineraryPlanner.plan(List.of(mild), places, Set.of(), Pace.NORMAL, limits);

        assertThat(result).hasSize(3);
        assertThat(result.stream().map(a -> a.place().getId()).distinct().count()).isEqualTo(3);
    }

    @Test
    void wishlistPlacesArePreferred() {
        RawDay mild = new RawDay(DAY, "FORECAST", 24, 14, 24, 14, 50, 0);
        Limits limits = ComfortCalculator.limits(3, 3, 3);

        List<Assignment> result = ItineraryPlanner.plan(List.of(mild), places, Set.of(3L), Pace.NORMAL, limits);

        Assignment first = result.get(0);
        assertThat(first.slot()).isEqualTo(TimeOfDay.MORNING);
        assertThat(first.place().getId()).isEqualTo(3L);
    }

    @Test
    void aVeryHotDayUsesOnlyIndoorPlaces() {
        RawDay hot = new RawDay(DAY, "FORECAST", 42, 30, 44, 30, 55, 0);
        Limits limits = ComfortCalculator.limits(1, 3, 3);

        List<Assignment> result = ItineraryPlanner.plan(List.of(hot), places, Set.of(), Pace.NORMAL, limits);

        assertThat(result).isNotEmpty();
        assertThat(result).allMatch(a -> a.place().isIndoor());
    }
}