package com.travel.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hotel_booking")
@Getter
@Setter
@NoArgsConstructor
public class HotelBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, unique = true)
    private String reference;

    private Long hotelId;
    private Long roomId;
    private String hotelName;
    private String destinationName;
    private String roomType;

    private LocalDate checkIn;
    private LocalDate checkOut;
    private int nights;
    private int guests;
    private int roomsBooked;
    private int pricePerNight;
    private int totalAmount;
    private int freeCancellationHours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING_PAYMENT;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime cancelledAt;
    private Integer refundAmount;
}