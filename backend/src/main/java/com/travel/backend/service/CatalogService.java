package com.travel.backend.service;

import com.travel.backend.dto.CatalogDtos.*;
import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final DestinationRepository destinations;
    private final ClimateRepository climates;
    private final PlaceRepository places;
    private final HotelRepository hotels;
    private final RoomRepository rooms;
    private final PackingRuleRepository packingRules;

    // ---------- helpers ----------
    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }

    private Destination destination(Long id) {
        return destinations.findById(id).orElseThrow(() -> notFound("Destination"));
    }

    private Hotel hotel(Long id) {
        return hotels.findById(id).orElseThrow(() -> notFound("Hotel"));
    }

    private HotelResponse toResponse(Hotel h) {
        return HotelResponse.from(h, rooms.minPrice(h.getId()));
    }

    // ---------- destinations ----------
    @Transactional(readOnly = true)
    public List<DestinationResponse> listDestinations() {
        return destinations.findAll().stream().map(DestinationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DestinationResponse getDestination(Long id) {
        return DestinationResponse.from(destination(id));
    }

    @Transactional
    public DestinationResponse createDestination(DestinationRequest r) {
        Destination d = new Destination();
        apply(d, r);
        return DestinationResponse.from(destinations.save(d));
    }

    @Transactional
    public DestinationResponse updateDestination(Long id, DestinationRequest r) {
        Destination d = destination(id);
        apply(d, r);
        return DestinationResponse.from(destinations.save(d));
    }

    @Transactional
    public void deleteDestination(Long id) {
        Destination d = destination(id);
        for (Hotel h : hotels.findByDestinationId(id)) {
            rooms.deleteByHotelId(h.getId());
        }
        hotels.deleteByDestinationId(id);
        places.deleteByDestinationId(id);
        climates.deleteByDestinationId(id);
        packingRules.deleteByDestinationId(id);
        destinations.delete(d);
    }

    private void apply(Destination d, DestinationRequest r) {
        d.setName(r.name().trim());
        d.setCountry(r.country().trim());
        d.setDescription(r.description());
        d.setLatitude(r.latitude());
        d.setLongitude(r.longitude());
        d.setCurrencyCode(r.currencyCode());
    }

    // ---------- climate ----------
    @Transactional(readOnly = true)
    public List<ClimateResponse> listClimate(Long destinationId) {
        destination(destinationId);
        return climates.findByDestinationIdOrderByMonth(destinationId).stream().map(ClimateResponse::from).toList();
    }

    @Transactional
    public ClimateResponse saveClimate(Long destinationId, ClimateRequest r) {
        Destination d = destination(destinationId);
        DestinationClimate c = climates.findByDestinationIdAndMonth(destinationId, r.month())
                .orElseGet(DestinationClimate::new);
        c.setDestination(d);
        c.setMonth(r.month());
        c.setAvgHighC(r.avgHighC());
        c.setAvgLowC(r.avgLowC());
        c.setAvgHumidity(r.avgHumidity());
        return ClimateResponse.from(climates.save(c));
    }

    @Transactional
    public void deleteClimate(Long id) {
        if (!climates.existsById(id)) throw notFound("Climate record");
        climates.deleteById(id);
    }

    // ---------- places ----------
    @Transactional(readOnly = true)
    public List<PlaceResponse> listPlaces(Long destinationId, Boolean indoor, PlaceCategory category) {
        List<Place> all = destinationId == null ? places.findAll() : places.findByDestinationId(destinationId);
        return all.stream()
                .filter(p -> indoor == null || p.isIndoor() == indoor)
                .filter(p -> category == null || p.getCategory() == category)
                .map(PlaceResponse::from).toList();
    }

    @Transactional
    public PlaceResponse createPlace(PlaceRequest r) {
        Place p = new Place();
        apply(p, r);
        return PlaceResponse.from(places.save(p));
    }

    @Transactional
    public PlaceResponse updatePlace(Long id, PlaceRequest r) {
        Place p = places.findById(id).orElseThrow(() -> notFound("Place"));
        apply(p, r);
        return PlaceResponse.from(places.save(p));
    }

    @Transactional
    public void deletePlace(Long id) {
        if (!places.existsById(id)) throw notFound("Place");
        places.deleteById(id);
    }

    private void apply(Place p, PlaceRequest r) {
        p.setDestination(destination(r.destinationId()));
        p.setName(r.name().trim());
        p.setCategory(r.category());
        p.setIndoor(r.indoor());
        p.setBestTime(r.bestTime());
        p.setDescription(r.description());
        p.setTicketPrice(r.ticketPrice());
        p.setVisitHours(r.visitHours());
        p.setLatitude(r.latitude());
        p.setLongitude(r.longitude());
    }

    // ---------- hotels ----------
    @Transactional(readOnly = true)
    public List<HotelResponse> listHotels(Long destinationId) {
        List<Hotel> all = destinationId == null ? hotels.findAll() : hotels.findByDestinationId(destinationId);
        return all.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public HotelResponse getHotel(Long id) {
        return toResponse(hotel(id));
    }

    @Transactional
    public HotelResponse createHotel(HotelRequest r) {
        Hotel h = new Hotel();
        apply(h, r);
        return toResponse(hotels.save(h));
    }

    @Transactional
    public HotelResponse updateHotel(Long id, HotelRequest r) {
        Hotel h = hotel(id);
        apply(h, r);
        return toResponse(hotels.save(h));
    }

    @Transactional
    public void deleteHotel(Long id) {
        Hotel h = hotel(id);
        rooms.deleteByHotelId(id);
        hotels.delete(h);
    }

    private void apply(Hotel h, HotelRequest r) {
        h.setDestination(destination(r.destinationId()));
        h.setName(r.name().trim());
        h.setAddress(r.address());
        h.setStars(r.stars());
        h.setRating(r.rating());
        h.setDescription(r.description());
        h.setAmenities(r.amenities());
        h.setFreeCancellationHours(r.freeCancellationHours());
        h.setLatitude(r.latitude());
        h.setLongitude(r.longitude());
    }

    // ---------- rooms ----------
    @Transactional(readOnly = true)
    public List<RoomResponse> listRooms(Long hotelId) {
        hotel(hotelId);
        return rooms.findByHotelId(hotelId).stream().map(RoomResponse::from).toList();
    }

    @Transactional
    public RoomResponse createRoom(Long hotelId, RoomRequest r) {
        Room room = new Room();
        room.setHotel(hotel(hotelId));
        apply(room, r);
        return RoomResponse.from(rooms.save(room));
    }

    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest r) {
        Room room = rooms.findById(id).orElseThrow(() -> notFound("Room"));
        apply(room, r);
        return RoomResponse.from(rooms.save(room));
    }

    @Transactional
    public void deleteRoom(Long id) {
        if (!rooms.existsById(id)) throw notFound("Room");
        rooms.deleteById(id);
    }

    private void apply(Room room, RoomRequest r) {
        room.setRoomType(r.roomType().trim());
        room.setCapacity(r.capacity());
        room.setPricePerNight(r.pricePerNight());
        room.setTotalRooms(r.totalRooms());
    }
}