package com.travel.backend.repository;

import com.travel.backend.entity.BookingStatus;
import com.travel.backend.entity.HotelBooking;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HotelBookingRepository extends JpaRepository<HotelBooking, Long> {
    List<HotelBooking> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<HotelBooking> findAllByOrderByCreatedAtDesc();
    Optional<HotelBooking> findByIdAndUserId(Long id, Long userId);

    /** Rooms of this type already taken on the given dates (confirmed, or pending and recent). */
    @Query("select sum(b.roomsBooked) from HotelBooking b where b.roomId = :roomId "
            + "and b.checkIn < :checkOut and b.checkOut > :checkIn "
            + "and (b.status = :confirmed or (b.status = :pending and b.createdAt > :cutoff))")
    Long bookedRooms(@Param("roomId") Long roomId, @Param("checkIn") LocalDate checkIn,
                     @Param("checkOut") LocalDate checkOut, @Param("confirmed") BookingStatus confirmed,
                     @Param("pending") BookingStatus pending, @Param("cutoff") LocalDateTime cutoff);
}