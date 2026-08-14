package com.tripnest.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class FareService {

    /*
     * Temporary base fare per seat.
     *
     * Later this can come from Schedule/Bus/Route.
     */
    private static final BigDecimal FARE_PER_SEAT =
            BigDecimal.valueOf(899);

    /*
     * Convenience fee per booking.
     */
    private static final BigDecimal CONVENIENCE_FEE =
            BigDecimal.valueOf(20);

    /*
     * GST / tax percentage.
     */
    private static final BigDecimal TAX_PERCENT =
            BigDecimal.valueOf(5);


    // =========================================================
    // CALCULATE FARE
    // =========================================================

    public FareBreakdown calculateFare(
            int seatCount,
            BigDecimal discount
    ) {
        return calculateFare(seatCount, discount, FARE_PER_SEAT);
    }

    public FareBreakdown calculateFare(
            int seatCount,
            BigDecimal discount,
            BigDecimal farePerSeat
    ) {

        if (seatCount <= 0) {

            throw new IllegalArgumentException(
                    "At least one seat must be selected."
            );
        }

        if (farePerSeat == null || farePerSeat.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Fare per seat must be greater than zero.");
        }

        if (discount == null) {
            discount = BigDecimal.ZERO;
        }

        if (discount.compareTo(
                BigDecimal.ZERO
        ) < 0) {

            discount = BigDecimal.ZERO;
        }

        /*
         * Base fare
         */
        BigDecimal baseFare =
                farePerSeat.multiply(
                        BigDecimal.valueOf(
                                seatCount
                        )
                );

        /*
         * Discount cannot exceed base fare.
         */
        discount =
                discount.min(baseFare);

        /*
         * Amount after discount.
         */
        BigDecimal taxableAmount =
                baseFare.subtract(
                        discount
                );

        /*
         * GST.
         */
        BigDecimal tax =
                taxableAmount
                        .multiply(
                                TAX_PERCENT
                        )
                        .divide(
                                BigDecimal.valueOf(100),
                                2,
                                RoundingMode.HALF_UP
                        );

        /*
         * Total amount.
         */
        BigDecimal total =
                taxableAmount
                        .add(tax)
                        .add(CONVENIENCE_FEE);

        return new FareBreakdown(
                scale(baseFare),
                scale(CONVENIENCE_FEE),
                scale(discount),
                scale(tax),
                scale(total)
        );
    }


    // =========================================================
    // CALCULATE FARE WITHOUT OFFER
    // =========================================================

    public FareBreakdown calculateFare(
            int seatCount
    ) {

        return calculateFare(
                seatCount,
                BigDecimal.ZERO
        );
    }


    // =========================================================
    // SCALE MONEY
    // =========================================================

    private BigDecimal scale(
            BigDecimal value
    ) {

        return value.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }


    // =========================================================
    // FARE RESPONSE
    // =========================================================

    public record FareBreakdown(

            BigDecimal baseFare,

            BigDecimal convenienceFee,

            BigDecimal discount,

            BigDecimal tax,

            BigDecimal total

    ) {
    }
}