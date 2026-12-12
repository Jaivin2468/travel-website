package com.travel.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class PackingRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // empty means the rule applies to every destination
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackingKind kind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackingMetric metric;

    private Integer minValue;
    private Integer maxValue;

    @Enumerated(EnumType.STRING)
    private PlaceCategory placeCategory;

    @Column(nullable = false, length = 300)
    private String text;
}