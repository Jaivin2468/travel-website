package com.travel.backend.service;

import com.travel.backend.dto.CatalogDtos.DestinationResponse;
import com.travel.backend.dto.ItineraryDtos.*;
import com.travel.backend.dto.TripDtos.DayWeather;
import com.travel.backend.dto.TripDtos.Limits;
import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ItineraryService {
    private static final int MAX_DAYS = 14;
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    private static final List<TimeOfDay> ALLOWED_SLOTS =
            List.of(TimeOfDay.MORNING, TimeOfDay.AFTERNOON, TimeOfDay.EVENING);

    private final UserRepository users;
    private final ItineraryRepository itineraries;
    private final ItineraryItemRepository items;
    private final DestinationRepository destinations;
    private final PlaceRepository places;
    private final WishlistRepository wishlist;
    private final HotelBookingRepository hotelBookings;
    private final CabBookingRepository cabBookings;
    private final TripService trips;

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }

    private User user(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Destination destination(Long id) {
        return destinations.findById(id).orElseThrow(() -> notFound("Destination"));
    }

    private Itinerary find(String email, Long id) {
        return itineraries.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> notFound("Itinerary"));
    }

    // ---------- create ----------
    @Transactional
    public ItineraryResponse generate(String email, ItineraryRequest r) {
        User u = user(email);
        Destination dest = destination(r.destinationId());
        LocalDate today = LocalDate.now();
        if (r.endDate().isBefore(r.startDate())) throw bad("End date must be on or after the start date");
        if (r.startDate().isBefore(today)) throw bad("Start date cannot be in the past");
        if (ChronoUnit.DAYS.between(r.startDate(), r.endDate()) + 1 > MAX_DAYS) {
            throw bad("Please plan up to " + MAX_DAYS + " days at a time");
        }

        Limits limits = ComfortCalculator.limits(u.getHeatTolerance(), u.getColdTolerance(), u.getHumidityTolerance());
        List<RawDay> days = trips.buildDays(dest, r.startDate(), r.endDate(), today, new ArrayList<>());

        Set<Long> wished = new HashSet<>();
        if (r.useWishlist()) {
            wishlist.findByUserIdOrderByCreatedAtDesc(u.getId()).stream()
                    .filter(w -> w.getType() == WishlistType.PLACE)
                    .forEach(w -> wished.add(w.getTargetId()));
        }
        List<Place> placeList = places.findByDestinationId(dest.getId());
        List<ItineraryPlanner.Assignment> plan = ItineraryPlanner.plan(days, placeList, wished, r.pace(), limits);

        Itinerary it = new Itinerary();
        it.setUser(u);
        it.setDestinationId(dest.getId());
        it.setTitle(dest.getName() + " trip, " + r.startDate().format(SHORT) + " to " + r.endDate().format(SHORT));
        it.setStartDate(r.startDate());
        it.setEndDate(r.endDate());
        it.setPace(r.pace());
        it.setHeatTolerance(u.getHeatTolerance());
        it.setColdTolerance(u.getColdTolerance());
        it.setHumidityTolerance(u.getHumidityTolerance());
        itineraries.save(it);

        for (ItineraryPlanner.Assignment a : plan) {
            ItineraryItem item = new ItineraryItem();
            item.setItinerary(it);
            item.setDate(a.date());
            item.setSlot(a.slot());
            item.setPosition(a.position());
            item.setPlaceId(a.place().getId());
            items.save(item);
        }
        return view(it);
    }

    // ---------- read ----------
    @Transactional(readOnly = true)
    public List<ItinerarySummary> list(String email) {
        return itineraries.findByUserIdOrderByCreatedAtDesc(user(email).getId()).stream()
                .map(it -> new ItinerarySummary(it.getId(), it.getTitle(),
                        destinations.findById(it.getDestinationId()).map(Destination::getName).orElse("(removed)"),
                        it.getStartDate(), it.getEndDate(), it.getPace(), items.countByItineraryId(it.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ItineraryResponse get(String email, Long id) {
        return view(find(email, id));
    }

    @Transactional
    public void delete(String email, Long id) {
        Itinerary it = find(email, id);
        items.deleteByItineraryId(it.getId());
        itineraries.delete(it);
    }

    // ---------- edit ----------
    @Transactional
    public ItineraryResponse addItem(String email, Long id, ItemCreateRequest r) {
        Itinerary it = find(email, id);
        checkDateAndSlot(it, r.date(), r.slot());
        Place p = checkPlace(it, r.placeId());
        ItineraryItem item = new ItineraryItem();
        item.setItinerary(it);
        item.setDate(r.date());
        item.setSlot(r.slot());
        item.setPlaceId(p.getId());
        item.setPosition(nextPosition(it.getId(), r.date(), r.slot()));
        items.save(item);
        return view(it);
    }

    @Transactional
    public ItineraryResponse updateItem(String email, Long id, Long itemId, ItemUpdateRequest r) {
        Itinerary it = find(email, id);
        ItineraryItem item = items.findByIdAndItineraryId(itemId, id).orElseThrow(() -> notFound("Activity"));
        LocalDate date = r.date() != null ? r.date() : item.getDate();
        TimeOfDay slot = r.slot() != null ? r.slot() : item.getSlot();
        checkDateAndSlot(it, date, slot);
        if (r.placeId() != null) {
            item.setPlaceId(checkPlace(it, r.placeId()).getId());
        }
        if (!date.equals(item.getDate()) || slot != item.getSlot()) {
            item.setPosition(nextPosition(it.getId(), date, slot));
            item.setDate(date);
            item.setSlot(slot);
        }
        items.save(item);
        return view(it);
    }

    @Transactional
    public ItineraryResponse removeItem(String email, Long id, Long itemId) {
        Itinerary it = find(email, id);
        ItineraryItem item = items.findByIdAndItineraryId(itemId, id).orElseThrow(() -> notFound("Activity"));
        items.delete(item);
        return view(it);
    }

    private void checkDateAndSlot(Itinerary it, LocalDate date, TimeOfDay slot) {
        if (date.isBefore(it.getStartDate()) || date.isAfter(it.getEndDate())) {
            throw bad("Choose a date inside the trip");
        }
        if (!ALLOWED_SLOTS.contains(slot)) throw bad("Choose morning, afternoon or evening");
    }

    private Place checkPlace(Itinerary it, Long placeId) {
        Place p = places.findById(placeId).orElseThrow(() -> bad("Place not found"));
        if (!p.getDestination().getId().equals(it.getDestinationId())) {
            throw bad("This place is not in the destination of the itinerary");
        }
        return p;
    }

    private int nextPosition(Long itineraryId, LocalDate date, TimeOfDay slot) {
        Integer max = items.maxPosition(itineraryId, date, slot);
        return max == null ? 0 : max + 1;
    }

    // ---------- build the response ----------
    private ItineraryResponse view(Itinerary it) {
        Destination dest = destination(it.getDestinationId());
        Limits limits = ComfortCalculator.limits(it.getHeatTolerance(), it.getColdTolerance(), it.getHumidityTolerance());
        List<String> notes = new ArrayList<>();
        List<RawDay> days = trips.buildDays(dest, it.getStartDate(), it.getEndDate(), LocalDate.now(), notes);

        List<ItineraryItem> list = new ArrayList<>(items.findByItineraryId(it.getId()));
        list.sort(Comparator.comparing(ItineraryItem::getDate)
                .thenComparing(ItineraryItem::getSlot)
                .thenComparingInt(ItineraryItem::getPosition));
        Map<Long, Place> placeMap = places.findAllById(
                        list.stream().map(ItineraryItem::getPlaceId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(Place::getId, p -> p));
        Set<Long> usedIds = placeMap.keySet();
        List<Place> indoorPool = places.findByDestinationId(dest.getId()).stream()
                .filter(Place::isIndoor).filter(p -> !usedIds.contains(p.getId())).toList();

        Long userId = it.getUser().getId();
        List<HotelBooking> stays = hotelBookings.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED && dest.getName().equals(b.getDestinationName()))
                .toList();
        List<CabBooking> rides = cabBookings.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED && dest.getId().equals(b.getDestinationId()))
                .toList();

        List<DayView> dayViews = new ArrayList<>();
        int alertCount = 0;
        for (RawDay d : days) {
            int score = ComfortCalculator.dayScore(d, limits);
            DayWeather weather = new DayWeather(d.date(), d.source(), d.highC(), d.lowC(), d.feelsHighC(),
                    d.feelsLowC(), d.humidity(), d.rainChance(), score, ComfortCalculator.scoreLabel(score));
            List<WeatherAlert> alerts = AlertCalculator.alertsFor(d, limits);
            alertCount += alerts.size();

            List<ItemView> itemViews = new ArrayList<>();
            for (ItineraryItem item : list) {
                if (!item.getDate().equals(d.date())) continue;
                Place p = placeMap.get(item.getPlaceId());
                if (p == null) continue;   // the admin deleted this place
                boolean warn = !p.isIndoor() && ComfortCalculator.outdoorScore(d, item.getSlot(), limits) < 50;
                String warning = warn
                        ? String.format("Outdoor plan, but it will feel about %d°C at that time.",
                        Math.round(ComfortCalculator.slotTemp(d, item.getSlot())))
                        : null;
                itemViews.add(new ItemView(item.getId(), item.getSlot(), item.getPosition(), p.getId(), p.getName(),
                        p.getCategory(), p.isIndoor(), p.getTicketPrice(), p.getVisitHours(),
                        p.getLatitude(), p.getLongitude(), warn, warning));
            }

            boolean needsIndoor = !alerts.isEmpty() || itemViews.stream().anyMatch(ItemView::weatherWarning);
            List<IndoorOption> options = needsIndoor
                    ? indoorPool.stream().limit(3)
                    .map(p -> new IndoorOption(p.getId(), p.getName(), p.getVisitHours(), p.getTicketPrice())).toList()
                    : List.of();

            String stay = stays.stream()
                    .filter(b -> !d.date().isBefore(b.getCheckIn()) && d.date().isBefore(b.getCheckOut()))
                    .map(HotelBooking::getHotelName).findFirst().orElse(null);
            List<String> cabs = rides.stream()
                    .filter(b -> b.getPickupTime().toLocalDate().equals(d.date()))
                    .map(b -> b.getPickupTime().toLocalTime() + " " + b.getPickupName() + " to " + b.getDropName())
                    .toList();

            dayViews.add(new DayView(d.date(), weather, alerts, options, itemViews, stay, cabs));
        }

        return new ItineraryResponse(it.getId(), it.getTitle(), DestinationResponse.from(dest), it.getStartDate(),
                it.getEndDate(), it.getPace(), limits, notes, dayViews, alertCount);
    }
}