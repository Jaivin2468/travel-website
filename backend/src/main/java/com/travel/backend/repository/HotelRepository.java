package com.travel.backend.repository;

import com.travel.backend.entity.Hotel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByDestinationId(Long destinationId);
    void deleteByDestinationId(Long destinationId);
}