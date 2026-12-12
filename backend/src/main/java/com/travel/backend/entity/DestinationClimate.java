package com.travel.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "destination_climate",
        uniqueConstraints = @UniqueConstraint(columnNames = {"destination_id", "month_no"}))
@Getter
@Setter
@NoArgsConstructor
public class DestinationClimate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Column(name = "month_no")
    private int month;

    private double avgHighC;
    private double avgLowC;
    private int avgHumidity;
}