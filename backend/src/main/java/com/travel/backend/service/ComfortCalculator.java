package com.travel.backend.service;

import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.dto.TripDtos.PlaceSuggestion;
import com.travel.backend.entity.DestinationClimate;
import com.travel.backend.entity.Place;
import com.travel.backend.entity.TimeOfDay;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

public final class ComfortCalculator {
    private ComfortCalculator() {
    }

    /** One day of weather: a live forecast or a monthly average. */
    public record RawDay(LocalDate date, String source, double highC, double lowC,
                         double feelsHighC, double feelsLowC, int humidity, int rainChance) {
    }

    public static Limits limits(int heat, int cold, int humidity) {
        int heatLimit = 26 + (int) Math.round((heat - 1) * 2.5);
        int coldLimit = 20 - (cold - 1) * 3;
        int humidityLimit = 55 + (humidity - 1) * 8;
        return new Limits(heatLimit, coldLimit, humidityLimit);
    }

    public static RawDay fromClimate(LocalDate date, DestinationClimate c) {
        double feelsHigh = c.getAvgHighC();
        if (c.getAvgHighC() >= 27 && c.getAvgHumidity() > 40) {
            feelsHigh += (c.getAvgHumidity() - 40) * 0.08;
        }
        return new RawDay(date, "CLIMATE_AVERAGE", c.getAvgHighC(), c.getAvgLowC(),
                Math.round(feelsHigh * 10) / 10.0, c.getAvgLowC(), c.getAvgHumidity(), 0);
    }

    /** Estimated "feels like" temperature at a time of day. */
    static double slotTemp(RawDay d, TimeOfDay slot) {
        double lo = d.feelsLowC();
        double hi = d.feelsHighC();
        return switch (slot) {
            case MORNING -> lo + 0.35 * (hi - lo);
            case EVENING -> lo + 0.6 * (hi - lo);
            case NIGHT -> lo + 0.15 * (hi - lo);
            case AFTERNOON, ANYTIME -> hi;
        };
    }

    /** Score from 0 to 100 for being outdoors at this time of day. */
    static double outdoorScore(RawDay d, TimeOfDay slot, Limits l) {
        double t = slotTemp(d, slot);
        double heatPenalty = 8 * Math.max(0, t - l.heatLimitC());
        double coldPenalty = 6 * Math.max(0, l.coldLimitC() - t);
        double humidityPenalty = t >= 24 ? 0.4 * Math.max(0, d.humidity() - l.humidityLimit()) : 0;
        double rainPenalty = 0.35 * d.rainChance();
        double score = 100 - heatPenalty - coldPenalty - humidityPenalty - rainPenalty;
        return Math.max(0, Math.min(100, score));
    }

    public static int dayScore(RawDay d, Limits l) {
        double score = 0.2 * outdoorScore(d, TimeOfDay.MORNING, l)
                + 0.5 * outdoorScore(d, TimeOfDay.AFTERNOON, l)
                + 0.3 * outdoorScore(d, TimeOfDay.EVENING, l);
        return (int) Math.round(score);
    }

    public static String scoreLabel(int score) {
        if (score >= 80) return "Very comfortable";
        if (score >= 60) return "Comfortable if you plan around the weather";
        if (score >= 40) return "Challenging";
        return "Not recommended for you";
    }

    static String verdict(int score) {
        if (score >= 80) return "Great choice";
        if (score >= 60) return "Good";
        if (score >= 40) return "Okay, go at the suggested time";
        return "Not comfortable for you";
    }

    private static String phrase(TimeOfDay t) {
        return switch (t) {
            case MORNING -> "in the morning";
            case AFTERNOON -> "in the afternoon";
            case EVENING -> "in the evening";
            case NIGHT -> "at night";
            case ANYTIME -> "during the day";
        };
    }

    private static double average(List<RawDay> days, ToDoubleFunction<RawDay> f) {
        return days.stream().mapToDouble(f).average().orElse(0);
    }

    public static PlaceSuggestion suggest(Place p, List<RawDay> days, Limits l) {
        double afternoonAvg = average(days, d -> outdoorScore(d, TimeOfDay.AFTERNOON, l));

        if (p.isIndoor()) {
            boolean refuge = afternoonAvg < 50;
            int score = refuge ? 95 : 85;
            TimeOfDay rec = (p.getBestTime() == TimeOfDay.ANYTIME && refuge) ? TimeOfDay.AFTERNOON : p.getBestTime();
            String reason = refuge ? "Indoors, so a good escape from the afternoon weather."
                    : "Indoors, so the weather does not affect it.";
            return build(p, rec, score, reason);
        }

        List<TimeOfDay> candidates = new ArrayList<>(List.of(TimeOfDay.MORNING, TimeOfDay.AFTERNOON, TimeOfDay.EVENING));
        if (p.getBestTime() == TimeOfDay.NIGHT) candidates.add(TimeOfDay.NIGHT);

        TimeOfDay best = candidates.get(0);
        double bestScore = -1;
        for (TimeOfDay slot : candidates) {
            double avg = average(days, d -> outdoorScore(d, slot, l)) + (slot == p.getBestTime() ? 5 : 0);
            if (avg > bestScore) {
                bestScore = avg;
                best = slot;
            }
        }
        final TimeOfDay rec = best;
        double avgTemp = average(days, d -> slotTemp(d, rec));
        double avgRain = average(days, d -> d.rainChance());

        String reason = String.format("Feels about %d°C %s; your comfort range is %d to %d°C.",
                Math.round(avgTemp), phrase(rec), l.coldLimitC(), l.heatLimitC());
        if (avgRain >= 40) reason += " Rain is likely, so carry a cover.";
        return build(p, rec, (int) Math.round(Math.min(100, bestScore)), reason);
    }

    private static PlaceSuggestion build(Place p, TimeOfDay rec, int score, String reason) {
        return new PlaceSuggestion(p.getId(), p.getName(), p.getCategory(), p.isIndoor(), p.getBestTime(),
                rec, score, verdict(score), reason, p.getTicketPrice(), p.getVisitHours(),
                p.getLatitude(), p.getLongitude());
    }
}