package com.travel.backend.config;

import com.travel.backend.entity.CabLocation;
import com.travel.backend.entity.CabRate;
import com.travel.backend.entity.Destination;
import com.travel.backend.repository.CabLocationRepository;
import com.travel.backend.repository.CabRateRepository;
import com.travel.backend.repository.DestinationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(3)
@Component
@RequiredArgsConstructor
public class CabSeeder implements CommandLineRunner {
    private final CabRateRepository rates;
    private final CabLocationRepository locations;
    private final DestinationRepository destinations;

    @Override
    public void run(String... args) {
        if (rates.count() == 0) {
            rate("Hatchback", 4, 150, 14);
            rate("Sedan", 4, 200, 18);
            rate("SUV", 6, 300, 24);
        }
        if (locations.count() == 0) {
            for (Destination d : destinations.findAll()) {
                if (d.getName().equals("Dubai")) {
                    location(d, "Dubai International Airport (DXB)", 25.2532, 55.3657);
                }
                if (d.getName().equals("Manali")) {
                    location(d, "Kullu-Manali Airport (Bhuntar)", 31.8767, 77.1544);
                    location(d, "Manali Bus Stand", 32.2396, 77.1887);
                }
            }
        }
    }

    private void rate(String name, int capacity, int baseFare, int perKm) {
        CabRate r = new CabRate();
        r.setName(name);
        r.setCapacity(capacity);
        r.setBaseFare(baseFare);
        r.setPerKm(perKm);
        rates.save(r);
    }

    private void location(Destination d, String name, double lat, double lng) {
        CabLocation l = new CabLocation();
        l.setDestinationId(d.getId());
        l.setName(name);
        l.setLatitude(lat);
        l.setLongitude(lng);
        locations.save(l);
    }
}