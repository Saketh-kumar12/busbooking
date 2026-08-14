package com.tripnest.service;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Schedule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RefundServiceTest {

    private final RefundService service = new RefundService();

    private Booking booking(int daysAhead, String amount) {
        Booking booking = new Booking();
        booking.setTotalAmount(new BigDecimal(amount));
        Schedule schedule = new Schedule();
        schedule.setDepartureDate(LocalDate.now().plusDays(daysAhead));
        booking.setSchedule(schedule);
        return booking;
    }

    @Test
    void givesFullRefundSevenOrMoreDaysBeforeDeparture() {
        assertEquals(new BigDecimal("1000.00"), service.calculateRefund(booking(7, "1000")));
    }

    @Test
    void givesSeventyFivePercentRefundThreeToSixDaysBeforeDeparture() {
        assertEquals(new BigDecimal("750.00"), service.calculateRefund(booking(3, "1000")));
    }

    @Test
    void givesFiftyPercentRefundOneOrTwoDaysBeforeDeparture() {
        assertEquals(new BigDecimal("500.00"), service.calculateRefund(booking(1, "1000")));
    }

    @Test
    void givesNoRefundOnDepartureDay() {
        assertEquals(new BigDecimal("0.00"), service.calculateRefund(booking(0, "1000")));
    }
}
