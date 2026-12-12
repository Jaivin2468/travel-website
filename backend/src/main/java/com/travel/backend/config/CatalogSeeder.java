package com.travel.backend.config;

import static com.travel.backend.entity.PlaceCategory.*;
import static com.travel.backend.entity.TimeOfDay.*;

import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Order(1)
@Component
@RequiredArgsConstructor
public class CatalogSeeder implements CommandLineRunner {
    private final DestinationRepository destinations;
    private final ClimateRepository climates;
    private final PlaceRepository places;
    private final HotelRepository hotels;
    private final RoomRepository rooms;

    @Override
    public void run(String... args) {
        if (destinations.count() > 0) return;
        seedDubai();
        seedManali();
    }

    private void seedDubai() {
        Destination d = destination("Dubai", "United Arab Emirates",
                "A desert city of skyscrapers, beaches and malls. Summers are extremely hot, so winter is the comfortable season.",
                25.2048, 55.2708, "AED");
        climate(d, new int[]{24, 25, 28, 33, 38, 40, 42, 42, 39, 35, 30, 26},
                new int[]{14, 15, 18, 21, 25, 28, 31, 31, 28, 24, 20, 16},
                new int[]{65, 62, 58, 50, 48, 52, 55, 58, 58, 57, 59, 64});

        place(d, "Burj Khalifa observation deck", LANDMARK, true, EVENING, 4000, 2.0, 25.1972, 55.2744, "Observation decks on the tallest tower. Sunset slots are popular.");
        place(d, "The Dubai Mall", MALL, true, AFTERNOON, 0, 4.0, 25.1985, 55.2796, "Huge air-conditioned mall with a fountain show in the evening.");
        place(d, "Dubai Aquarium and Underwater Zoo", THEME_PARK, true, AFTERNOON, 3500, 2.5, 25.1985, 55.2796, "Large indoor aquarium inside the Dubai Mall.");
        place(d, "Museum of the Future", MUSEUM, true, MORNING, 3600, 2.5, 25.2193, 55.2819, "Exhibits about technology and the future, fully indoors.");
        place(d, "Dubai Frame", LANDMARK, false, EVENING, 1200, 1.5, 25.2350, 55.3004, "Giant frame with city views from the top.");
        place(d, "Jumeirah Beach", BEACH, false, MORNING, 0, 3.0, 25.1413, 55.1853, "Free public beach. Go early or late, as midday is very hot.");
        place(d, "Dubai Marina Walk", LANDMARK, false, EVENING, 0, 2.0, 25.0805, 55.1403, "Waterfront promenade with cafes and boats.");
        place(d, "Desert safari", DESERT, false, EVENING, 4500, 5.0, 24.8700, 55.5300, "Dune drive, camel ride and dinner camp after sunset.");
        place(d, "Gold Souk", MARKET, false, EVENING, 0, 1.5, 25.2866, 55.2970, "Traditional market in Deira, best in the cooler evening.");
        place(d, "Al Fahidi Historical Neighbourhood", LANDMARK, false, MORNING, 0, 2.0, 25.2634, 55.2974, "Old Dubai lanes, small museums and galleries.");
        place(d, "Dubai Creek abra ride", ADVENTURE, false, EVENING, 25, 0.5, 25.2640, 55.2990, "Short traditional boat ride across the creek.");
        place(d, "Ski Dubai", ADVENTURE, true, AFTERNOON, 5500, 3.0, 25.1181, 55.2007, "Indoor ski slope inside Mall of the Emirates, a cold break from the heat.");
        place(d, "Global Village", THEME_PARK, false, EVENING, 600, 4.0, 25.0714, 55.3072, "Seasonal cultural park with food and shopping. Check the opening dates.");
        place(d, "Dubai Miracle Garden", PARK, false, MORNING, 2300, 2.5, 25.0600, 55.2447, "Flower garden, seasonal. Check the opening dates.");
        place(d, "Atlantis Aquaventure Waterpark", THEME_PARK, false, MORNING, 6500, 6.0, 25.1304, 55.1171, "Water slides and rides on Palm Jumeirah.");

        hotel(d, "Marina View Residency", 4, 4.3, "Wi-Fi,Pool,Breakfast,Gym", 48, 25.0800, 55.1400, 8500, 12500);
        hotel(d, "Creekside Heritage Inn", 3, 4.0, "Wi-Fi,Breakfast,Airport shuttle", 24, 25.2650, 55.3000, 5200, 8000);
        hotel(d, "Downtown Skyline Suites", 5, 4.7, "Wi-Fi,Pool,Spa,Gym,Breakfast", 72, 25.1950, 55.2750, 18000, 26000);
        hotel(d, "Jumeirah Sands Beach Hotel", 4, 4.4, "Wi-Fi,Private beach,Pool,Breakfast", 48, 25.1400, 55.1850, 11000, 16000);
        hotel(d, "Budget Bay Rooms", 2, 3.8, "Wi-Fi,AC", 0, 25.2700, 55.3100, 3200, 5000);
    }

    private void seedManali() {
        Destination d = destination("Manali", "India",
                "A Himalayan hill town in Himachal Pradesh. Cool in summer and snowy in winter.",
                32.2432, 77.1892, "INR");
        climate(d, new int[]{8, 10, 15, 20, 24, 27, 24, 23, 22, 19, 14, 10},
                new int[]{-2, 0, 4, 8, 12, 15, 16, 15, 12, 7, 2, -1},
                new int[]{60, 60, 55, 50, 50, 60, 80, 82, 70, 55, 55, 58});

        place(d, "Solang Valley", ADVENTURE, false, MORNING, 500, 3.0, 32.3160, 77.1580, "Meadows with paragliding and snow activities in season.");
        place(d, "Hadimba Devi Temple", TEMPLE, false, MORNING, 0, 1.0, 32.2478, 77.1800, "Wooden temple inside a cedar forest.");
        place(d, "Mall Road", MARKET, false, EVENING, 0, 2.0, 32.2432, 77.1892, "Main shopping street with food stalls and cafes.");
        place(d, "Old Manali", MARKET, false, AFTERNOON, 0, 2.5, 32.2580, 77.1760, "Relaxed cafes and shops across the river.");
        place(d, "Rohtang Pass", MOUNTAIN, false, MORNING, 800, 6.0, 32.3716, 77.2466, "High mountain pass. Seasonal, needs a permit and is often closed in winter.");
        place(d, "Jogini Waterfall", PARK, false, MORNING, 0, 2.5, 32.2770, 77.1900, "Short trek to a waterfall near Vashisht.");
        place(d, "Vashisht Hot Springs", TEMPLE, false, ANYTIME, 0, 1.0, 32.2650, 77.1920, "Natural hot water springs, especially pleasant in the cold.");
        place(d, "Gadhan Thekchhokling Gompa", TEMPLE, true, AFTERNOON, 0, 1.0, 32.2440, 77.1870, "Peaceful Tibetan monastery in the town.");

        hotel(d, "Pine Valley Cottage", 3, 4.2, "Wi-Fi,Heater,Breakfast,Mountain view", 48, 32.2500, 77.1800, 3500, 5500);
        hotel(d, "Riverside Heights Resort", 4, 4.4, "Wi-Fi,Heater,Spa,Restaurant", 72, 32.2700, 77.1900, 6500, 9500);
        hotel(d, "Mall Road Stay", 2, 3.9, "Wi-Fi,Heater", 24, 32.2430, 77.1890, 1800, 2800);
    }

    private Destination destination(String name, String country, String description,
                                    double lat, double lng, String currency) {
        Destination d = new Destination();
        d.setName(name);
        d.setCountry(country);
        d.setDescription(description);
        d.setLatitude(lat);
        d.setLongitude(lng);
        d.setCurrencyCode(currency);
        return destinations.save(d);
    }

    private void climate(Destination d, int[] high, int[] low, int[] humidity) {
        for (int m = 0; m < 12; m++) {
            DestinationClimate c = new DestinationClimate();
            c.setDestination(d);
            c.setMonth(m + 1);
            c.setAvgHighC(high[m]);
            c.setAvgLowC(low[m]);
            c.setAvgHumidity(humidity[m]);
            climates.save(c);
        }
    }

    private void place(Destination d, String name, PlaceCategory category, boolean indoor, TimeOfDay best,
                       int price, double hours, double lat, double lng, String description) {
        Place p = new Place();
        p.setDestination(d);
        p.setName(name);
        p.setCategory(category);
        p.setIndoor(indoor);
        p.setBestTime(best);
        p.setTicketPrice(price);
        p.setVisitHours(hours);
        p.setLatitude(lat);
        p.setLongitude(lng);
        p.setDescription(description);
        places.save(p);
    }

    private void hotel(Destination d, String name, int stars, double rating, String amenities,
                       int freeCancelHours, double lat, double lng, int standardPrice, int familyPrice) {
        Hotel h = new Hotel();
        h.setDestination(d);
        h.setName(name);
        h.setAddress(d.getName());
        h.setStars(stars);
        h.setRating(rating);
        h.setAmenities(amenities);
        h.setFreeCancellationHours(freeCancelHours);
        h.setLatitude(lat);
        h.setLongitude(lng);
        h.setDescription("Sample hotel for testing.");
        hotels.save(h);
        room(h, "Standard room", 2, standardPrice, 10);
        room(h, "Family room", 4, familyPrice, 5);
    }

    private void room(Hotel h, String type, int capacity, int price, int total) {
        Room r = new Room();
        r.setHotel(h);
        r.setRoomType(type);
        r.setCapacity(capacity);
        r.setPricePerNight(price);
        r.setTotalRooms(total);
        rooms.save(r);
    }
}