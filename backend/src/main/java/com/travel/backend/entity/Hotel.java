package com.travel.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Column(nullable = false)
    private String name;

    private String address;
    private int stars;
    private double rating;

    @Column(length = 2000)
    private String description;

    @Column(length = 500)
    private String amenities;

    private int freeCancellationHours;
    private Double latitude;
    private Double longitude;
}
