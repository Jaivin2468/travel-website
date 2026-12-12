package com.travel.backend.repository;

import com.travel.backend.entity.Room;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByHotelId(Long hotelId);
    void deleteByHotelId(Long hotelId);

    @Query("select min(r.pricePerNight) from Room r where r.hotel.id = :hotelId")
    Integer minPrice(@Param("hotelId") Long hotelId);
}