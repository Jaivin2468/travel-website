package com.travel.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.travel.backend.dto.ItineraryDtos.WeatherAlert;
import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class AlertCalculatorTest {
    private static final Limits LIMITS = ComfortCalculator.limits(4, 3, 3);   // heat 34, cold 14, humidity 71

    private static RawDay day(double feelsHigh, double feelsLow, int humidity, int rain) {
        return new RawDay(LocalDate.of(2027, 7, 10), "FORECAST", feelsHigh, feelsLow, feelsHigh, feelsLow, humidity, rain);
    }

    @Test
    void extremeHeatIsASevereAlert() {
        List<WeatherAlert> alerts = AlertCalculator.alertsFor(day(44, 30, 50, 0), LIMITS);
        assertThat(alerts).extracting(WeatherAlert::type, WeatherAlert::level).containsExactly(tuple("HEAT", "SEVERE"));
    }

    @Test
    void veryHotIsAWarning() {
        List<WeatherAlert> alerts = AlertCalculatorTest.alerts(39, 25, 50, 0);
        assertThat(alerts).extracting(WeatherAlert::type, WeatherAlert::level).containsExactly(tuple("HEAT", "WARNING"));
    }

    @Test
    void aMildDayHasNoAlerts() {
        assertThat(AlertCalculator.alertsFor(day(28, 20, 50, 10), LIMITS)).isEmpty();
    }

    @Test
    void heavyRainIsASevereAlert() {
        List<WeatherAlert> alerts = AlertCalculator.alertsFor(day(28, 20, 50, 85), LIMITS);
        assertThat(alerts).extracting(WeatherAlert::type, WeatherAlert::level).containsExactly(tuple("RAIN", "SEVERE"));
    }

    @Test
    void freezingNightsBelowTheColdLimitAreSevere() {
        List<WeatherAlert> alerts = AlertCalculator.alertsFor(day(10, 0, 40, 0), LIMITS);
        assertThat(alerts).extracting(WeatherAlert::type, WeatherAlert::level).containsExactly(tuple("COLD", "SEVERE"));
    }

    private static List<WeatherAlert> alerts(double feelsHigh, double feelsLow, int humidity, int rain) {
        return AlertCalculator.alertsFor(day(feelsHigh, feelsLow, humidity, rain), LIMITS);
    }
}