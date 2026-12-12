package com.travel.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlaceCategory category;

    private boolean indoor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeOfDay bestTime;

    @Column(length = 2000)
    private String description;

    private int ticketPrice;
    private double visitHours;
    private Double latitude;
    private Double longitude;
}