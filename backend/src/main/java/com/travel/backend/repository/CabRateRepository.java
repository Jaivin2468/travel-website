package com.travel.backend.repository;

import com.travel.backend.entity.CabRate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabRateRepository extends JpaRepository<CabRate, Long> {
}