package com.travel.backend.repository;

import com.travel.backend.entity.PackingRule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PackingRuleRepository extends JpaRepository<PackingRule, Long> {
    List<PackingRule> findByDestinationIsNullOrDestinationId(Long destinationId);
    void deleteByDestinationId(Long destinationId);
}