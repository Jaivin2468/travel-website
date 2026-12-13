package com.travel.backend.config;

import static com.travel.backend.entity.PlaceCategory.*;
import static com.travel.backend.entity.TimeOfDay.*;

import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(4)
@Component
@RequiredArgsConstructor
public class ExtraDestinationSeeder implements CommandLineRunner {
    private final DestinationRepository destinations;
    private final ClimateRepository climates;
    private final PlaceRepository places;
    private final HotelRepository hotels;
    private final RoomRepository rooms;
    private final CabLocationRepository cabLocations;

    @Override
    public void run(String... args) {
        if (!exists("Goa")) seedGoa();
        if (!exists("Leh")) seedLeh();
    }

    private boolean exists(String name) {
        return destinations.findAll().stream().anyMatch(d -> d.getName().equals(name));
    }

    private void seedGoa() {
        Destination d = destination("Goa", "India",
                "A coastal state with beaches, old churches and a relaxed pace. Warm all year, and hot and humid before and during the monsoon.",
                15.4909, 73.8278, "INR");
        climate(d, new int[]{32, 33, 33, 34, 34, 31, 29, 29, 30, 32, 33, 32},
                new int[]{21, 21, 23, 25, 26, 25, 24, 24, 24, 24, 23, 22},
                new int[]{65, 67, 70, 72, 74, 86, 90, 90, 85, 78, 70, 65});

        place(d, "Baga Beach", BEACH, false, EVENING, 0, 3.0, 15.5553, 73.7517, "Lively beach with water sports and beach shacks.");
        place(d, "Calangute Beach", BEACH, false, MORNING, 0, 2.5, 15.5439, 73.7553, "Long, wide beach, calmer in the morning.");
        place(d, "Fort Aguada", LANDMARK, false, EVENING, 0, 1.5, 15.4927, 73.7737, "Old Portuguese fort with sea views.");
        place(d, "Basilica of Bom Jesus", TEMPLE, true, MORNING, 0, 1.0, 15.5009, 73.9116, "Famous church in Old Goa. Dress modestly.");
        place(d, "Panjim Church", TEMPLE, true, AFTERNOON, 0, 0.5, 15.4989, 73.8291, "White church in the middle of Panaji.");
        place(d, "Fontainhas Latin Quarter", LANDMARK, false, MORNING, 0, 2.0, 15.4989, 73.8278, "Colourful old streets of Panaji.");
        place(d, "Dudhsagar Falls", PARK, false, MORNING, 600, 5.0, 15.3144, 74.3143, "Tall waterfall, usually reached by jeep. Seasonal, so check access.");
        place(d, "Anjuna Flea Market", MARKET, false, EVENING, 0, 2.5, 15.5736, 73.7406, "Weekly market. Check the day and timings.");

        hotel(d, "Baga Breeze Resort", 4, 4.2, "Wi-Fi,Pool,Breakfast,AC", 48, 15.5560, 73.7530, 6500, 9500);
        hotel(d, "Panjim Heritage Stay", 3, 4.0, "Wi-Fi,Breakfast,AC", 24, 15.4990, 73.8280, 3800, 5800);
        hotel(d, "Calangute Sands Beach Hotel", 4, 4.3, "Wi-Fi,Private beach,Pool,AC", 72, 15.5430, 73.7550, 7500, 11000);

        location(d, "Dabolim Airport (GOI)", 15.3808, 73.8314);
    }

    private void seedLeh() {
        Destination d = destination("Leh", "India",
                "A high-altitude cold desert in Ladakh with monasteries and mountain passes. Very cold winters and mild summers. The air is thin and dry, so allow time to adjust.",
                34.1526, 77.5771, "INR");
        climate(d, new int[]{-2, 2, 8, 14, 19, 24, 28, 27, 23, 16, 8, 2},
                new int[]{-14, -11, -5, 0, 5, 9, 13, 12, 7, 0, -7, -12},
                new int[]{45, 42, 36, 32, 32, 30, 36, 42, 36, 32, 36, 42});

        place(d, "Leh Palace", LANDMARK, false, MORNING, 50, 1.5, 34.1647, 77.5847, "Old royal palace above the town with wide views.");
        place(d, "Shanti Stupa", LANDMARK, false, EVENING, 0, 1.5, 34.1799, 77.5803, "Hilltop white stupa, popular at sunset.");
        place(d, "Thiksey Monastery", TEMPLE, false, MORNING, 30, 2.0, 34.0558, 77.6683, "Large hilltop monastery, lovely for the morning prayers.");
        place(d, "Hemis Monastery", TEMPLE, false, AFTERNOON, 100, 2.5, 33.9111, 77.7014, "One of the biggest monasteries of Ladakh.");
        place(d, "Leh Main Bazaar", MARKET, false, EVENING, 0, 2.0, 34.1650, 77.5850, "Shops, cafes and Kashmiri and Tibetan crafts.");
        place(d, "Khardung La", MOUNTAIN, false, MORNING, 0, 4.0, 34.2780, 77.6040, "Very high mountain pass. Permit and road status apply.");
        place(d, "Pangong Lake", MOUNTAIN, false, MORNING, 0, 8.0, 33.7595, 78.6674, "A very long day trip. A permit is needed, so check the current rules.");

        hotel(d, "Leh Valley Lodge", 3, 4.1, "Wi-Fi,Heater,Breakfast", 48, 34.1620, 77.5830, 3000, 4800);
        hotel(d, "Himalayan Heights Hotel", 4, 4.4, "Wi-Fi,Heater,Restaurant,Mountain view", 72, 34.1700, 77.5900, 6000, 8800);

        location(d, "Kushok Bakula Rimpochee Airport (IXL)", 34.1359, 77.5465);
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

    private void location(Destination d, String name, double lat, double lng) {
        CabLocation l = new CabLocation();
        l.setDestinationId(d.getId());
        l.setName(name);
        l.setLatitude(lat);
        l.setLongitude(lng);
        cabLocations.save(l);
    }
}