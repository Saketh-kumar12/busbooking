package com.tripnest.service;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Payment;
import com.tripnest.enums.BookingStatus;
import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.PaymentStatus;
import com.tripnest.exception.ResourceNotFoundException;
import com.tripnest.exception.BusinessException;
import com.tripnest.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    private final BookingService bookingService;

    private final OfferService offerService;

    private final TicketService ticketService;

    private final EmailService emailService;

    private final PassengerService passengerService;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingService bookingService,
            OfferService offerService,
            TicketService ticketService,
            EmailService emailService,
            PassengerService passengerService
    ) {

        this.paymentRepository =
                paymentRepository;

        this.bookingService =
                bookingService;

        this.offerService =
                offerService;

        this.ticketService =
                ticketService;

        this.emailService = emailService;
        this.passengerService = passengerService;
    }

    // =========================================================
    // CREATE PAYMENT
    // =========================================================

    @Transactional
    public Payment createPayment(
            Long bookingId,
            PaymentMethod paymentMethod
    ) {

        if (bookingId == null) {

            throw new ResourceNotFoundException(
                    "Booking ID cannot be null."
            );
        }

        if (paymentMethod == null) {

            throw new ResourceNotFoundException(
                    "Payment method is required."
            );
        }

        Booking booking =
                bookingService.getBooking(
                        bookingId
                );

        if (booking.getPassengerCount() == null || booking.getPassengerCount() <= 0) {
            throw new BusinessException("Booking has no passengers.");
        }
        if (passengerService.getBookingPassengers(bookingId).size() != booking.getPassengerCount()) {
            throw new BusinessException("Complete passenger details before making payment.");
        }

        /*
         * Payment can only be created
         * for a pending booking.
         */
        if (booking.getStatus()
                != BookingStatus.PENDING) {

            throw new ResourceNotFoundException(
                    "Payment cannot be created for this booking."
            );
        }

        /*
         * Prevent duplicate payment.
         */
        if (paymentRepository
                .findByBookingId(
                        bookingId
                )
                .isPresent()) {

            throw new ResourceNotFoundException(
                    "Payment already exists for this booking."
            );
        }

        Payment payment =
                new Payment();

        /*
         * Booking
         */
        payment.setBooking(
                booking
        );

        /*
         * Internal payment reference
         */
        payment.setPaymentId(
                generatePaymentId()
        );

        /*
         * Amount
         */
        payment.setAmount(
                booking.getTotalAmount()
        );

        /*
         * Payment method
         */
        payment.setPaymentMethod(
                paymentMethod
        );

        /*
         * Initial payment status
         */
        payment.setPaymentStatus(
                PaymentStatus.PENDING
        );

        /*
         * Transaction ID is NOT set here.
         *
         * It will be received after
         * successful payment.
         */
        payment.setTransactionId(
                null
        );

        payment.setCreatedAt(
                LocalDateTime.now()
        );

        return paymentRepository.save(
                payment
        );
    }

    // =========================================================
    // PAYMENT SUCCESS
    // =========================================================

    @Transactional
    public Payment markPaymentSuccess(
            Long paymentId,
            String transactionId) {

        Payment payment = getPayment(paymentId);

        /*
         * Idempotency.
         */
        if (payment.getPaymentStatus()
                == PaymentStatus.SUCCESS) {

            return payment;
        }

        /*
         * Refunded payment cannot become successful.
         */
        if (payment.getPaymentStatus()
                == PaymentStatus.REFUNDED
                ||
            payment.getPaymentStatus()
                == PaymentStatus.REFUND_INITIATED) {

            throw new BusinessException(
                    "Payment has already been refunded."
            );
        }

        /*
         * Only PENDING payment can succeed.
         */
        if (payment.getPaymentStatus()
                != PaymentStatus.PENDING) {

            throw new BusinessException(
                    "Payment cannot be completed. Current status: "
                            + payment.getPaymentStatus()
            );
        }

        if (transactionId == null ||
                transactionId.isBlank()) {

            throw new BusinessException(
                    "Transaction ID is required."
            );
        }

        Booking booking = payment.getBooking();

        if (booking == null) {
            throw new BusinessException(
                    "Payment is not associated with a booking."
            );
        }

        /*
         * IMPORTANT:
         *
         * Confirm the booking FIRST.
         *
         * This verifies:
         * - Booking is PENDING
         * - Seats exist
         * - Seats are LOCKED
         * - Seat locks have not expired
         *
         * If this fails, the entire transaction rolls back.
         */
        Booking confirmedBooking =
                bookingService.confirmBooking(
                        booking.getId()
                );

        /*
         * Only after the booking is successfully
         * confirmed do we mark the payment SUCCESS.
         */
        payment.setPaymentStatus(
                PaymentStatus.SUCCESS
        );

        payment.setTransactionId(
                transactionId
        );

        payment.setPaidAt(
                LocalDateTime.now()
        );

        payment.setGatewayMethod("mock");

        paymentRepository.save(payment);

        /*
         * Increment offer usage only after
         * successful booking confirmation.
         */
        if (confirmedBooking.getOffer() != null) {

            offerService.incrementUsage(
                    confirmedBooking
                            .getOffer()
                            .getId()
            );
        }

        /*
         * Generate ticket.
         */
        String ticketNumber =
                ticketService.generateTicket(
                        confirmedBooking
                );

        /*
         * Email must not cause a successful
         * booking to fail.
         */
        try {

            emailService.sendBookingConfirmation(
                    confirmedBooking,
                    ticketNumber
            );

        } catch (Exception ex) {

            System.err.println(
                    "Booking confirmed but email failed: "
                            + ex.getMessage()
            );
        }

        return payment;
    }
    // =========================================================
    // PAYMENT FAILED
    // =========================================================

    @Transactional
    public Payment markPaymentFailed(
            Long paymentId,
            String failureReason
    ) {

        Payment payment =
                getPayment(
                        paymentId
                );

        /*
         * A successful payment cannot
         * later become failed.
         */
        if (payment.getPaymentStatus()
                == PaymentStatus.SUCCESS) {

            throw new ResourceNotFoundException(
                    "Successful payment cannot be marked failed."
            );
        }

        /*
         * Already failed payment.
         */
        if (payment.getPaymentStatus()
                == PaymentStatus.FAILED) {

            return payment;
        }

        payment.setPaymentStatus(
                PaymentStatus.FAILED
        );

        payment.setFailureReason(
                failureReason
        );

        paymentRepository.save(
                payment
        );

        /*
         * Release the locked seats.
         */
        Booking booking =
                payment.getBooking();

        bookingService
                .releaseSeatsForPaymentFailure(
                        booking.getId()
                );

        return payment;
    }

    // =========================================================
    // GET PAYMENT
    // =========================================================

    @Transactional(readOnly = true)
    public Payment getPayment(
            Long paymentId
    ) {

        if (paymentId == null) {

            throw new ResourceNotFoundException(
                    "Payment ID cannot be null."
            );
        }

        return paymentRepository
                .findByIdWithBookingAndUser(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found."
                        )
                );
    }

    // =========================================================
    // GENERATE PAYMENT REFERENCE
    // =========================================================

    private String generatePaymentId() {

        return "PAY-" +
                UUID.randomUUID()
                        .toString()
                        .replace(
                                "-",
                                ""
                        )
                        .substring(
                                0,
                                16
                        )
                        .toUpperCase();
    }
}