package com.travel.backend.repository;

import com.travel.backend.entity.DestinationClimate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClimateRepository extends JpaRepository<DestinationClimate, Long> {
    List<DestinationClimate> findByDestinationIdOrderByMonth(Long destinationId);
    Optional<DestinationClimate> findByDestinationIdAndMonth(Long destinationId, int month);
    void deleteByDestinationId(Long destinationId);
}