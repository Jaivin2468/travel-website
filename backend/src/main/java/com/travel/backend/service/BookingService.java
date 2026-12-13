package com.travel.backend.service;

import static com.travel.backend.entity.BookingStatus.CANCELLED;
import static com.travel.backend.entity.BookingStatus.CONFIRMED;
import static com.travel.backend.entity.BookingStatus.PENDING_PAYMENT;

import com.travel.backend.dto.BookingDtos.*;
import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BookingService {
    private static final int HOLD_MINUTES = 15;
    private static final int MAX_NIGHTS = 30;

    private final UserRepository users;
    private final RoomRepository rooms;
    private final DestinationRepository destinations;
    private final HotelBookingRepository hotelBookings;
    private final CabBookingRepository cabBookings;
    private final CabService cabService;
    private final PaymentService payments;

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }

    private static String newReference(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    private User user(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    // ---------- hotel bookings ----------
    @Transactional
    public HotelBookingResponse bookHotel(String email, HotelBookingRequest r) {
        User u = user(email);
        Room room = rooms.findById(r.roomId()).orElseThrow(() -> notFound("Room"));
        Hotel hotel = room.getHotel();

        if (r.checkIn().isBefore(LocalDate.now())) throw bad("Check-in date cannot be in the past");
        if (!r.checkOut().isAfter(r.checkIn())) throw bad("Check-out must be after check-in");
        int nights = (int) ChronoUnit.DAYS.between(r.checkIn(), r.checkOut());
        if (nights > MAX_NIGHTS) throw bad("You can book up to " + MAX_NIGHTS + " nights at a time");

        int maxGuests = room.getCapacity() * r.rooms();
        if (r.guests() > maxGuests) {
            throw bad("This room type fits at most " + maxGuests + " guests for " + r.rooms() + " room(s)");
        }

        Long taken = hotelBookings.bookedRooms(room.getId(), r.checkIn(), r.checkOut(),
                CONFIRMED, PENDING_PAYMENT, LocalDateTime.now().minusMinutes(HOLD_MINUTES));
        int alreadyBooked = taken == null ? 0 : taken.intValue();
        if (alreadyBooked + r.rooms() > room.getTotalRooms()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough rooms are available for these dates");
        }

        HotelBooking b = new HotelBooking();
        b.setUser(u);
        b.setReference(newReference("HB"));
        b.setHotelId(hotel.getId());
        b.setRoomId(room.getId());
        b.setHotelName(hotel.getName());
        b.setDestinationName(hotel.getDestination().getName());
        b.setRoomType(room.getRoomType());
        b.setCheckIn(r.checkIn());
        b.setCheckOut(r.checkOut());
        b.setNights(nights);
        b.setGuests(r.guests());
        b.setRoomsBooked(r.rooms());
        b.setPricePerNight(room.getPricePerNight());
        b.setTotalAmount(room.getPricePerNight() * nights * r.rooms());
        b.setFreeCancellationHours(hotel.getFreeCancellationHours());
        return HotelBookingResponse.from(hotelBookings.save(b));
    }

    @Transactional(readOnly = true)
    public HotelBookingResponse getHotel(String email, Long id) {
        return HotelBookingResponse.from(findHotel(email, id));
    }

    @Transactional(readOnly = true)
    public RefundPreview hotelRefundPreview(String email, Long id) {
        HotelBooking b = findHotel(email, id);
        if (b.getStatus() == CANCELLED) throw bad("This booking is already cancelled");
        RefundPolicy.Outcome o = RefundPolicy.hotel(b, LocalDateTime.now());
        return new RefundPreview(o.amount(), b.getTotalAmount(), o.message());
    }

    @Transactional
    public HotelBookingResponse cancelHotel(String email, Long id) {
        HotelBooking b = findHotel(email, id);
        if (b.getStatus() == CANCELLED) throw bad("This booking is already cancelled");
        RefundPolicy.Outcome o = RefundPolicy.hotel(b, LocalDateTime.now());
        b.setStatus(CANCELLED);
        b.setCancelledAt(LocalDateTime.now());
        b.setRefundAmount(o.amount());
        hotelBookings.save(b);
        payments.refund(BookingKind.HOTEL, b.getId(), o.amount());
        return HotelBookingResponse.from(b);
    }

    private HotelBooking findHotel(String email, Long id) {
        return hotelBookings.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> notFound("Booking"));
    }

    // ---------- cab bookings ----------
    @Transactional
    public CabBookingResponse bookCab(String email, CabBookingRequest r) {
        User u = user(email);
        Destination dest = destinations.findById(r.destinationId()).orElseThrow(() -> notFound("Destination"));
        if (!r.pickupTime().isAfter(LocalDateTime.now().plusMinutes(30))) {
            throw bad("Pickup time must be at least 30 minutes from now");
        }
        CabQuote q = cabService.quote(dest.getId(), r.pickup(), r.drop(), r.cabRateId());
        if (r.passengers() > q.capacity()) throw bad("This cab fits at most " + q.capacity() + " passengers");

        CabBooking b = new CabBooking();
        b.setUser(u);
        b.setReference(newReference("CB"));
        b.setDestinationId(dest.getId());
        b.setDestinationName(dest.getName());
        b.setPickupName(q.pickupName());
        b.setDropName(q.dropName());
        b.setPickupTime(r.pickupTime());
        b.setCabType(q.cabType());
        b.setPassengers(r.passengers());
        b.setDistanceKm(q.distanceKm());
        b.setTotalAmount(q.fare());
        return CabBookingResponse.from(cabBookings.save(b));
    }

    @Transactional(readOnly = true)
    public CabBookingResponse getCab(String email, Long id) {
        return CabBookingResponse.from(findCab(email, id));
    }

    @Transactional(readOnly = true)
    public RefundPreview cabRefundPreview(String email, Long id) {
        CabBooking b = findCab(email, id);
        if (b.getStatus() == CANCELLED) throw bad("This booking is already cancelled");
        RefundPolicy.Outcome o = RefundPolicy.cab(b, LocalDateTime.now());
        return new RefundPreview(o.amount(), b.getTotalAmount(), o.message());
    }

    @Transactional
    public CabBookingResponse cancelCab(String email, Long id) {
        CabBooking b = findCab(email, id);
        if (b.getStatus() == CANCELLED) throw bad("This booking is already cancelled");
        RefundPolicy.Outcome o = RefundPolicy.cab(b, LocalDateTime.now());
        b.setStatus(CANCELLED);
        b.setCancelledAt(LocalDateTime.now());
        b.setRefundAmount(o.amount());
        cabBookings.save(b);
        payments.refund(BookingKind.CAB, b.getId(), o.amount());
        return CabBookingResponse.from(b);
    }

    private CabBooking findCab(String email, Long id) {
        return cabBookings.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> notFound("Booking"));
    }

    // ---------- lists ----------
    @Transactional(readOnly = true)
    public MyBookings mine(String email) {
        Long userId = user(email).getId();
        return new MyBookings(
                hotelBookings.findByUserIdOrderByCreatedAtDesc(userId).stream().map(HotelBookingResponse::from).toList(),
                cabBookings.findByUserIdOrderByCreatedAtDesc(userId).stream().map(CabBookingResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public MyBookings all() {
        return new MyBookings(
                hotelBookings.findAllByOrderByCreatedAtDesc().stream().map(HotelBookingResponse::from).toList(),
                cabBookings.findAllByOrderByCreatedAtDesc().stream().map(CabBookingResponse::from).toList());
    }
}