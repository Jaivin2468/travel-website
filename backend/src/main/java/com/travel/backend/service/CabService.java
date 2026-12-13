package com.travel.backend.service;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.entity.CabLocation;
import com.travel.backend.entity.CabRate;
import com.travel.backend.repository.*;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CabService {
    private static final double ROAD_FACTOR = 1.3;

    private final CabRateRepository rates;
    private final CabLocationRepository locations;
    private final HotelRepository hotels;
    private final PlaceRepository places;

    private record Point(String name, Double lat, Double lng) {
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }

    // ---------- cab rates ----------
    @Transactional(readOnly = true)
    public List<CabRateResponse> listRates() {
        return rates.findAll().stream().map(CabRateResponse::from).toList();
    }

    @Transactional
    public CabRateResponse createRate(CabRateRequest r) {
        CabRate rate = new CabRate();
        apply(rate, r);
        return CabRateResponse.from(rates.save(rate));
    }

    @Transactional
    public CabRateResponse updateRate(Long id, CabRateRequest r) {
        CabRate rate = rates.findById(id).orElseThrow(() -> notFound("Cab type"));
        apply(rate, r);
        return CabRateResponse.from(rates.save(rate));
    }

    @Transactional
    public void deleteRate(Long id) {
        if (!rates.existsById(id)) throw notFound("Cab type");
        rates.deleteById(id);
    }

    private void apply(CabRate rate, CabRateRequest r) {
        rate.setName(r.name().trim());
        rate.setCapacity(r.capacity());
        rate.setBaseFare(r.baseFare());
        rate.setPerKm(r.perKm());
    }

    // ---------- cab locations ----------
    @Transactional(readOnly = true)
    public List<CabLocationResponse> listLocations() {
        return locations.findAll().stream().map(CabLocationResponse::from).toList();
    }

    @Transactional
    public CabLocationResponse createLocation(CabLocationRequest r) {
        CabLocation l = new CabLocation();
        apply(l, r);
        return CabLocationResponse.from(locations.save(l));
    }

    @Transactional
    public CabLocationResponse updateLocation(Long id, CabLocationRequest r) {
        CabLocation l = locations.findById(id).orElseThrow(() -> notFound("Location"));
        apply(l, r);
        return CabLocationResponse.from(locations.save(l));
    }

    @Transactional
    public void deleteLocation(Long id) {
        if (!locations.existsById(id)) throw notFound("Location");
        locations.deleteById(id);
    }

    private void apply(CabLocation l, CabLocationRequest r) {
        l.setDestinationId(r.destinationId());
        l.setName(r.name().trim());
        l.setLatitude(r.latitude());
        l.setLongitude(r.longitude());
    }

    // ---------- pickup points and fare ----------
    @Transactional(readOnly = true)
    public List<CabPoint> points(Long destinationId) {
        List<CabPoint> result = new ArrayList<>();
        locations.findByDestinationId(destinationId)
                .forEach(l -> result.add(new CabPoint("LOCATION", l.getId(), l.getName())));
        hotels.findByDestinationId(destinationId)
                .forEach(h -> result.add(new CabPoint("HOTEL", h.getId(), h.getName())));
        places.findByDestinationId(destinationId)
                .forEach(p -> result.add(new CabPoint("PLACE", p.getId(), p.getName())));
        return result;
    }

    @Transactional(readOnly = true)
    public CabQuote quote(Long destinationId, LocationRef pickup, LocationRef drop, Long cabRateId) {
        CabRate rate = rates.findById(cabRateId).orElseThrow(() -> notFound("Cab type"));
        if (pickup.kind().equals(drop.kind()) && pickup.id().equals(drop.id())) {
            throw bad("Pickup and drop must be different places");
        }
        Point from = resolve(pickup, destinationId);
        Point to = resolve(drop, destinationId);

        double km = GeoUtil.km(from.lat(), from.lng(), to.lat(), to.lng()) * ROAD_FACTOR;
        km = Math.max(1.0, Math.round(km * 10) / 10.0);
        int fare = rate.getBaseFare() + (int) Math.round(rate.getPerKm() * km);
        return new CabQuote(km, fare, from.name(), to.name(), rate.getName(), rate.getCapacity());
    }

    private Point resolve(LocationRef ref, Long destinationId) {
        Point p = switch (ref.kind()) {
            case "LOCATION" -> locations.findById(ref.id())
                    .filter(l -> l.getDestinationId().equals(destinationId))
                    .map(l -> new Point(l.getName(), l.getLatitude(), l.getLongitude())).orElse(null);
            case "HOTEL" -> hotels.findById(ref.id())
                    .filter(h -> h.getDestination().getId().equals(destinationId))
                    .map(h -> new Point(h.getName(), h.getLatitude(), h.getLongitude())).orElse(null);
            case "PLACE" -> places.findById(ref.id())
                    .filter(x -> x.getDestination().getId().equals(destinationId))
                    .map(x -> new Point(x.getName(), x.getLatitude(), x.getLongitude())).orElse(null);
            default -> null;
        };
        if (p == null) throw bad("Pickup or drop point not found for this destination");
        if (p.lat() == null || p.lng() == null) {
            throw bad(p.name() + " has no map position, so the distance cannot be worked out");
        }
        return p;
    }
}