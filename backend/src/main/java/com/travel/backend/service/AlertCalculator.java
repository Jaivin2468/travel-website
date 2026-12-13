package com.travel.backend.service;

import com.travel.backend.dto.ItineraryDtos.WeatherAlert;
import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.util.ArrayList;
import java.util.List;

public final class AlertCalculator {
    private AlertCalculator() {
    }

    public static List<WeatherAlert> alertsFor(RawDay d, Limits l) {
        List<WeatherAlert> alerts = new ArrayList<>();

        double heatExcess = d.feelsHighC() - l.heatLimitC();
        if (heatExcess >= 8) {
            alerts.add(new WeatherAlert("HEAT", "SEVERE",
                    String.format("Extreme heat: it will feel like %.0f°C, far above your comfort limit of %d°C.",
                            d.feelsHighC(), l.heatLimitC()),
                    "Keep outdoor plans for early morning or after sunset, drink water often, and rest indoors in the afternoon."));
        } else if (heatExcess >= 4) {
            alerts.add(new WeatherAlert("HEAT", "WARNING",
                    String.format("Very hot: it will feel like %.0f°C, above your comfort limit of %d°C.",
                            d.feelsHighC(), l.heatLimitC()),
                    "Do outdoor visits in the morning or evening and spend the afternoon indoors."));
        }

        double coldDeficit = l.coldLimitC() - d.feelsLowC();
        if (coldDeficit >= 8) {
            alerts.add(new WeatherAlert("COLD", "SEVERE",
                    String.format("Very cold: it will feel like %.0f°C, far below your comfort limit of %d°C.",
                            d.feelsLowC(), l.coldLimitC()),
                    "Wear warm layers, avoid early morning outdoor plans and keep an indoor backup."));
        } else if (coldDeficit >= 4) {
            alerts.add(new WeatherAlert("COLD", "WARNING",
                    String.format("Cold: it will feel like %.0f°C, below your comfort limit of %d°C.",
                            d.feelsLowC(), l.coldLimitC()),
                    "Dress in layers and prefer the warmer part of the day for outdoor plans."));
        }

        if (d.rainChance() >= 80) {
            alerts.add(new WeatherAlert("RAIN", "SEVERE",
                    "Heavy rain is likely (" + d.rainChance() + "% chance).",
                    "Carry rain protection and move outdoor plans indoors."));
        } else if (d.rainChance() >= 60) {
            alerts.add(new WeatherAlert("RAIN", "WARNING",
                    "Rain is likely (" + d.rainChance() + "% chance).",
                    "Carry an umbrella and keep an indoor option ready for outdoor plans."));
        }

        if (d.humidity() >= l.humidityLimit() + 15 && d.feelsHighC() >= 24) {
            alerts.add(new WeatherAlert("HUMIDITY", "WARNING",
                    "Very humid (" + d.humidity() + "%), so it will feel hotter and stickier.",
                    "Take frequent breaks in air-conditioned places and drink plenty of water."));
        }
        return alerts;
    }
}