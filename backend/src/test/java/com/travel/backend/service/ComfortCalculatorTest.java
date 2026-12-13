package com.travel.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.entity.DestinationClimate;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ComfortCalculatorTest {
    private static final LocalDate DAY = LocalDate.of(2027, 1, 10);

    private static RawDay day(double high, double low, double feelsHigh, int humidity, int rain) {
        return new RawDay(DAY, "FORECAST", high, low, feelsHigh, low, humidity, rain);
    }

    @Test
    void limitsFollowTheSliders() {
        assertThat(ComfortCalculator.limits(1, 1, 1)).isEqualTo(new Limits(26, 20, 55));
        assertThat(ComfortCalculator.limits(5, 5, 5)).isEqualTo(new Limits(36, 8, 87));
    }

    @Test
    void mildDayInsideTheComfortRangeScoresFull() {
        Limits limits = ComfortCalculator.limits(3, 3, 3);
        assertThat(ComfortCalculator.dayScore(day(24, 14, 24, 50, 0), limits)).isEqualTo(100);
    }

    @Test
    void veryHotDayIsNotRecommendedForSomeoneWhoDislikesHeat() {
        Limits limits = ComfortCalculator.limits(1, 3, 3);
        int score = ComfortCalculator.dayScore(day(42, 30, 43, 55, 0), limits);
        assertThat(score).isLessThan(20);
        assertThat(ComfortCalculator.scoreLabel(score)).isEqualTo("Not recommended for you");
    }

    @Test
    void certainRainLowersTheScore() {
        Limits limits = ComfortCalculator.limits(3, 3, 3);
        int score = ComfortCalculator.dayScore(day(24, 14, 24, 50, 100), limits);
        assertThat(score).isEqualTo(65);
        assertThat(ComfortCalculator.scoreLabel(score)).isEqualTo("Comfortable if you plan around the weather");
    }

    @Test
    void climateAverageAddsAHumidityAdjustmentToTheFeelsLikeTemperature() {
        DestinationClimate c = new DestinationClimate();
        c.setAvgHighC(42);
        c.setAvgLowC(30);
        c.setAvgHumidity(58);
        RawDay d = ComfortCalculator.fromClimate(DAY, c);
        assertThat(d.source()).isEqualTo("CLIMATE_AVERAGE");
        assertThat(d.feelsHighC()).isCloseTo(43.4, within(0.01));
    }
}