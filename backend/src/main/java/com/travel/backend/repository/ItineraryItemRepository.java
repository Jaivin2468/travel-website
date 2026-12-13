package com.travel.backend.repository;

import com.travel.backend.entity.ItineraryItem;
import com.travel.backend.entity.TimeOfDay;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItineraryItemRepository extends JpaRepository<ItineraryItem, Long> {
    List<ItineraryItem> findByItineraryId(Long itineraryId);
    Optional<ItineraryItem> findByIdAndItineraryId(Long id, Long itineraryId);
    long countByItineraryId(Long itineraryId);
    void deleteByItineraryId(Long itineraryId);

    @Query("select max(i.position) from ItineraryItem i where i.itinerary.id = :itineraryId "
            + "and i.date = :date and i.slot = :slot")
    Integer maxPosition(@Param("itineraryId") Long itineraryId, @Param("date") LocalDate date,
                        @Param("slot") TimeOfDay slot);
}