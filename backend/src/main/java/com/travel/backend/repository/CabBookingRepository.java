package com.travel.backend.repository;

import com.travel.backend.entity.CabBooking;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabBookingRepository extends JpaRepository<CabBooking, Long> {
    List<CabBooking> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<CabBooking> findAllByOrderByCreatedAtDesc();
    Optional<CabBooking> findByIdAndUserId(Long id, Long userId);
}