package com.tripnest.service;

import com.tripnest.entity.Booking;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class RefundService {

    public BigDecimal calculateRefund(
            Booking booking
    ) {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking is required."
            );
        }

        BigDecimal amount =
                booking.getTotalAmount();

        LocalDate today =
                LocalDate.now();

        LocalDate departure =
                booking.getSchedule()
                        .getDepartureDate();

        long days =
                ChronoUnit.DAYS.between(
                        today,
                        departure
                );

        BigDecimal refundPercentage;

        if (days >= 7) {

            refundPercentage =
                    BigDecimal.valueOf(100);

        } else if (days >= 3) {

            refundPercentage =
                    BigDecimal.valueOf(75);

        } else if (days >= 1) {

            refundPercentage =
                    BigDecimal.valueOf(50);

        } else {

            refundPercentage =
                    BigDecimal.ZERO;
        }

        return amount
                .multiply(refundPercentage)
                .divide(
                        BigDecimal.valueOf(100),
                        2,
                        RoundingMode.HALF_UP
                );
    }
}