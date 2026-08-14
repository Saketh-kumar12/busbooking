package com.tripnest.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FareServiceTest {

    private final FareService service = new FareService();

    @Test
    void calculatesFareForTwoSeatsWithoutDiscount() {
        FareService.FareBreakdown fare = service.calculateFare(2, BigDecimal.ZERO, BigDecimal.valueOf(899));

        assertEquals(new BigDecimal("1798.00"), fare.baseFare());
        assertEquals(new BigDecimal("20.00"), fare.convenienceFee());
        assertEquals(new BigDecimal("0.00"), fare.discount());
        assertEquals(new BigDecimal("89.90"), fare.tax());
        assertEquals(new BigDecimal("1907.90"), fare.total());
    }

    @Test
    void capsDiscountAtBaseFare() {
        FareService.FareBreakdown fare = service.calculateFare(1, BigDecimal.valueOf(5000), BigDecimal.valueOf(899));

        assertEquals(new BigDecimal("899.00"), fare.discount());
        assertEquals(new BigDecimal("0.00"), fare.tax());
        assertEquals(new BigDecimal("20.00"), fare.total());
    }

    @Test
    void rejectsZeroSeats() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFare(0, BigDecimal.ZERO));
        assertEquals("At least one seat must be selected.", ex.getMessage());
    }

    @Test
    void rejectsInvalidFare() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calculateFare(1, BigDecimal.ZERO, BigDecimal.ZERO));
    }
}
