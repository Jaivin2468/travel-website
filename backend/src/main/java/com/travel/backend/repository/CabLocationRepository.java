package com.travel.backend.repository;

import com.travel.backend.entity.CabLocation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabLocationRepository extends JpaRepository<CabLocation, Long> {
    List<CabLocation> findByDestinationId(Long destinationId);
}