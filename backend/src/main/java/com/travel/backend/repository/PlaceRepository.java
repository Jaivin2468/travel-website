package com.travel.backend.repository;

import com.travel.backend.entity.Place;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place, Long> {
    List<Place> findByDestinationId(Long destinationId);
    void deleteByDestinationId(Long destinationId);
}