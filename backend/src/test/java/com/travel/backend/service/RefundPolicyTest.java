package com.travel.backend.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.travel.backend.entity.BookingStatus;
import com.travel.backend.entity.CabBooking;
import com.travel.backend.entity.HotelBooking;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class RefundPolicyTest {

    /** 3 nights at 8,500 for one room, check-in on 10 January 2027. */
    private static HotelBooking hotel(BookingStatus status, int freeHours) {
        HotelBooking b = new HotelBooking();
        b.setStatus(status);
        b.setCheckIn(LocalDate.of(2027, 1, 10));
        b.setFreeCancellationHours(freeHours);
        b.setPricePerNight(8500);
        b.setRoomsBooked(1);
        b.setTotalAmount(25500);
        return b;
    }

    private static CabBooking cab(BookingStatus status) {
        CabBooking b = new CabBooking();
        b.setStatus(status);
        b.setPickupTime(LocalDateTime.of(2027, 1, 10, 10, 0));
        b.setTotalAmount(900);
        return b;
    }

    @Test
    void hotelFullRefundInsideTheFreeCancellationWindow() {
        var o = RefundPolicy.hotel(hotel(BookingStatus.CONFIRMED, 48), LocalDateTime.of(2027, 1, 5, 10, 0));
        assertThat(o.amount()).isEqualTo(25500);
    }

    @Test
    void hotelChargesTheFirstNightAfterTheFreeWindow() {
        var o = RefundPolicy.hotel(hotel(BookingStatus.CONFIRMED, 48), LocalDateTime.of(2027, 1, 9, 10, 0));
        assertThat(o.amount()).isEqualTo(17000);
    }

    @Test
    void hotelWithNoFreeCancellationAlwaysChargesTheFirstNight() {
        var o = RefundPolicy.hotel(hotel(BookingStatus.CONFIRMED, 0), LocalDateTime.of(2027, 1, 5, 10, 0));
        assertThat(o.amount()).isEqualTo(17000);
    }

    @Test
    void hotelGivesNoRefundOnceTheStayHasStarted() {
        var o = RefundPolicy.hotel(hotel(BookingStatus.CONFIRMED, 48), LocalDateTime.of(2027, 1, 10, 15, 0));
        assertThat(o.amount()).isZero();
    }

    @Test
    void unpaidBookingsHaveNothingToRefund() {
        var o = RefundPolicy.hotel(hotel(BookingStatus.PENDING_PAYMENT, 48), LocalDateTime.of(2027, 1, 5, 10, 0));
        assertThat(o.amount()).isZero();
    }

    @Test
    void cabFullRefundAtLeastTwoHoursBeforePickup() {
        var o = RefundPolicy.cab(cab(BookingStatus.CONFIRMED), LocalDateTime.of(2027, 1, 10, 7, 0));
        assertThat(o.amount()).isEqualTo(900);
    }

    @Test
    void cabHalfRefundWithinTwoHoursOfPickup() {
        var o = RefundPolicy.cab(cab(BookingStatus.CONFIRMED), LocalDateTime.of(2027, 1, 10, 9, 0));
        assertThat(o.amount()).isEqualTo(450);
    }

    @Test
    void cabNoRefundAfterPickupTime() {
        var o = RefundPolicy.cab(cab(BookingStatus.CONFIRMED), LocalDateTime.of(2027, 1, 10, 11, 0));
        assertThat(o.amount()).isZero();
    }
}