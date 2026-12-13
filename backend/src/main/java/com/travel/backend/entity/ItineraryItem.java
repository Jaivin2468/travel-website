package com.travel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "itinerary_item")
@Getter
@Setter
@NoArgsConstructor
public class ItineraryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_id")
    private Itinerary itinerary;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "slot", nullable = false)
    private TimeOfDay slot;

    @Column(name = "position_no")
    private int position;

    private Long placeId;
}