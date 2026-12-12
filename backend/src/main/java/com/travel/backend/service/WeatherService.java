package com.travel.backend.service;

import com.travel.backend.service.ComfortCalculator.RawDay;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class WeatherService {
    private final RestClient client;

    public WeatherService() {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(8));
        this.client = RestClient.builder()
                .baseUrl("https://api.open-meteo.com")
                .requestFactory(factory)
                .build();
    }

    /** Live forecast days keyed by date, or an empty map if the forecast could not be fetched. */
    @SuppressWarnings("unchecked")
    public Map<LocalDate, RawDay> fetchDaily(double lat, double lon, LocalDate start, LocalDate end) {
        try {
            Map<String, Object> body = client.get()
                    .uri(u -> u.path("/v1/forecast")
                            .queryParam("latitude", lat)
                            .queryParam("longitude", lon)
                            .queryParam("daily", "temperature_2m_max,temperature_2m_min,apparent_temperature_max,"
                                    + "apparent_temperature_min,precipitation_probability_max")
                            .queryParam("hourly", "relative_humidity_2m")
                            .queryParam("timezone", "auto")
                            .queryParam("start_date", start.toString())
                            .queryParam("end_date", end.toString())
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {
                    });

            Map<String, Object> daily = (Map<String, Object>) body.get("daily");
            Map<String, Object> hourly = (Map<String, Object>) body.get("hourly");
            List<?> times = (List<?>) daily.get("time");
            List<?> high = (List<?>) daily.get("temperature_2m_max");
            List<?> low = (List<?>) daily.get("temperature_2m_min");
            List<?> feelsHigh = (List<?>) daily.get("apparent_temperature_max");
            List<?> feelsLow = (List<?>) daily.get("apparent_temperature_min");
            List<?> rain = (List<?>) daily.get("precipitation_probability_max");

            // average the hourly humidity for each day
            Map<String, double[]> humidity = new HashMap<>();
            List<?> hourTimes = (List<?>) hourly.get("time");
            List<?> hourHumidity = (List<?>) hourly.get("relative_humidity_2m");
            for (int i = 0; i < hourTimes.size(); i++) {
                if (hourHumidity.get(i) == null) continue;
                String day = hourTimes.get(i).toString().substring(0, 10);
                double[] sum = humidity.computeIfAbsent(day, k -> new double[2]);
                sum[0] += ((Number) hourHumidity.get(i)).doubleValue();
                sum[1] += 1;
            }

            Map<LocalDate, RawDay> result = new HashMap<>();
            for (int i = 0; i < times.size(); i++) {
                String day = times.get(i).toString();
                double[] h = humidity.get(day);
                double hi = num(high, i, 25);
                double lo = num(low, i, 15);
                result.put(LocalDate.parse(day), new RawDay(LocalDate.parse(day), "FORECAST",
                        round1(hi), round1(lo), round1(num(feelsHigh, i, hi)), round1(num(feelsLow, i, lo)),
                        h == null ? 50 : (int) Math.round(h[0] / h[1]), (int) Math.round(num(rain, i, 0))));
            }
            return result;
        } catch (Exception e) {
            log.warn("Open-Meteo forecast failed: {}", e.getMessage());
            return Map.of();
        }
    }

    private static double num(List<?> list, int i, double fallback) {
        if (list == null || i >= list.size() || list.get(i) == null) return fallback;
        return ((Number) list.get(i)).doubleValue();
    }

    private static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }
}