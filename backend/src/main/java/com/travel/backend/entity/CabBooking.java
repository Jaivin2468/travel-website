package com.travel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cab_booking")
@Getter
@Setter
@NoArgsConstructor
public class CabBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, unique = true)
    private String reference;

    private Long destinationId;
    private String destinationName;
    private String pickupName;
    private String dropName;
    private LocalDateTime pickupTime;
    private String cabType;
    private int passengers;
    private double distanceKm;
    private int totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING_PAYMENT;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime cancelledAt;
    private Integer refundAmount;
}