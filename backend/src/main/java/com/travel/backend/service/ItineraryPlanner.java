package com.travel.backend.service;

import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.entity.Pace;
import com.travel.backend.entity.Place;
import com.travel.backend.entity.TimeOfDay;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ItineraryPlanner {
    private ItineraryPlanner() {
    }

    /** A place is never used in a slot where the outdoor comfort score is below this. */
    private static final double MIN_COMFORT = 40;

    public record Assignment(LocalDate date, TimeOfDay slot, int position, Place place) {
    }

    static List<TimeOfDay> slotsFor(Pace pace) {
        return switch (pace) {
            case RELAXED -> List.of(TimeOfDay.MORNING, TimeOfDay.EVENING);
            case NORMAL -> List.of(TimeOfDay.MORNING, TimeOfDay.AFTERNOON, TimeOfDay.EVENING);
            case PACKED -> List.of(TimeOfDay.MORNING, TimeOfDay.MORNING, TimeOfDay.AFTERNOON, TimeOfDay.EVENING);
        };
    }

    public static List<Assignment> plan(List<RawDay> days, List<Place> places, Set<Long> wished,
                                        Pace pace, Limits limits) {
        List<Assignment> result = new ArrayList<>();
        Set<Long> used = new HashSet<>();

        for (RawDay day : days) {
            Place previous = null;
            for (TimeOfDay slot : slotsFor(pace)) {
                Place best = null;
                double bestScore = -1;
                for (Place p : places) {
                    if (used.contains(p.getId())) continue;
                    double comfort = comfort(p, day, slot, limits);
                    if (comfort < MIN_COMFORT) continue;
                    double score = comfort + bonus(p, slot, previous, wished);
                    if (score > bestScore) {
                        bestScore = score;
                        best = p;
                    }
                }
                if (best != null) {
                    int position = (int) result.stream()
                            .filter(a -> a.date().equals(day.date()) && a.slot() == slot).count();
                    result.add(new Assignment(day.date(), slot, position, best));
                    used.add(best.getId());
                    previous = best;
                }
            }
        }
        return result;
    }

    private static double comfort(Place p, RawDay day, TimeOfDay slot, Limits limits) {
        double outdoor = ComfortCalculator.outdoorScore(day, slot, limits);
        if (!p.isIndoor()) return outdoor;
        return outdoor < 50 ? 90 : 75;
    }

    private static double bonus(Place p, TimeOfDay slot, Place previous, Set<Long> wished) {
        double b = 0;
        if (p.getBestTime() == slot) b += 5;
        if (wished.contains(p.getId())) b += 15;
        if (previous != null) {
            if (previous.getLatitude() != null && previous.getLongitude() != null
                    && p.getLatitude() != null && p.getLongitude() != null) {
                double km = GeoUtil.km(previous.getLatitude(), previous.getLongitude(),
                        p.getLatitude(), p.getLongitude());
                b += Math.max(0, 10 - km);
            }
            if (previous.getCategory() == p.getCategory()) b -= 8;
        }
        if (p.getVisitHours() > 4.5) b -= 10;
        return b;
    }
}