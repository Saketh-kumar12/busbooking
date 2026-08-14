package com.tripnest.service;

import com.tripnest.entity.Booking;
import com.tripnest.entity.BookingSeat;
import com.tripnest.entity.Offer;
import com.tripnest.entity.Schedule;
import com.tripnest.entity.Seat;
import com.tripnest.entity.User;

import com.tripnest.enums.BookingStatus;
import com.tripnest.enums.SeatStatus;
import com.tripnest.exception.BookingException;
import com.tripnest.exception.ResourceNotFoundException;
import com.tripnest.repository.BookingRepository;
import com.tripnest.repository.BookingSeatRepository;
import com.tripnest.repository.SeatRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;

    private final BookingSeatRepository bookingSeatRepository;

    private final SeatRepository seatRepository;

    private final UserService userService;

    private final ScheduleService scheduleService;

    private final FareService fareService;

    private final OfferService offerService;

    private final RefundService refundService;


    public BookingService(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            SeatRepository seatRepository,
            UserService userService,
            ScheduleService scheduleService,
            FareService fareService,
            OfferService offerService,
            RefundService refundService
    ) {

        this.bookingRepository =
                bookingRepository;

        this.bookingSeatRepository =
                bookingSeatRepository;

        this.seatRepository =
                seatRepository;

        this.userService =
                userService;

        this.scheduleService =
                scheduleService;

        this.fareService =
                fareService;

        this.offerService =
                offerService;

        this.refundService =
                refundService;
    }

    @Transactional(readOnly = true)
    public List<Booking> getCustomerBookings(Long userId) {

        return bookingRepository.findBookingsForDashboard(
                userId,
                org.springframework.data.domain.PageRequest.of(0, 5)
        );
    }

    @Transactional(readOnly = true)
    public long getCustomerBookingCount(Long userId) {

        return bookingRepository.countByUserId(userId);
    }

    @Transactional(readOnly = true)
    public long getConfirmedBookingCount(Long userId) {

        return bookingRepository.countByUserIdAndStatus(
                userId,
                BookingStatus.CONFIRMED
        );
    }

    // =========================================================
    // CREATE BOOKING - WITHOUT OFFER
    // =========================================================

    @Transactional
    public Booking createBooking(
            Long userId,
            Long scheduleId,
            List<Long> seatIds
    ) {

        return createBooking(
                userId,
                scheduleId,
                seatIds,
                null
        );
    }


    // =========================================================
    // CREATE BOOKING - WITH OFFER
    // =========================================================

    @Transactional
    public Booking createBooking(
            Long userId,
            Long scheduleId,
            List<Long> seatIds,
            String offerCode
    ) {

        // -----------------------------------------------------
        // Validate seats
        // -----------------------------------------------------

        if (seatIds == null || seatIds.isEmpty()) {
            throw new BookingException("At least one seat must be selected.");
        }
        if (seatIds.size() > 10) {
            throw new BookingException("You can book a maximum of 10 seats per transaction.");
        }

        Set<Long> uniqueSeatIds =
                new HashSet<>(
                        seatIds
                );

        if (uniqueSeatIds.size()
                != seatIds.size()) {

            throw new BookingException("Duplicate seats selected.");
        }


        // -----------------------------------------------------
        // Load user
        // -----------------------------------------------------

        User user =
                userService.getUserById(
                        userId
                );


        // -----------------------------------------------------
        // Load schedule
        // -----------------------------------------------------

        Schedule schedule = scheduleService.getById(scheduleId);

        if (schedule.getStatus() != com.tripnest.enums.ScheduleStatus.SCHEDULED) {
            throw new BookingException("This schedule is not available for booking.");
        }
        if (schedule.getDepartureDate().isBefore(java.time.LocalDate.now())) {
            throw new BookingException("This trip has already departed.");
        }


        // -----------------------------------------------------
        // Validate duplicate booking
        // -----------------------------------------------------

        validateDuplicateBooking(
                userId,
                scheduleId,
                seatIds
        );


        // -----------------------------------------------------
        // Lock existing booking-seat rows
        // -----------------------------------------------------

        bookingSeatRepository
                .findSeatsForUpdate(
                        scheduleId,
                        uniqueSeatIds
                );


        // -----------------------------------------------------
        // Check availability
        // -----------------------------------------------------

        List<BookingSeat> unavailable =
                bookingSeatRepository
                        .findUnavailableSeats(
                                scheduleId,
                                uniqueSeatIds,
                                LocalDateTime.now()
                        );

        if (!unavailable.isEmpty()) {

            throw new IllegalStateException(
                    "One or more selected seats are no longer available."
            );
        }


        // -----------------------------------------------------
        // Load seats
        // -----------------------------------------------------

        List<Seat> seats =
                seatRepository.findAllById(
                        uniqueSeatIds
                );

        if (seats.size()
                != uniqueSeatIds.size()) {

            throw new ResourceNotFoundException(
                    "One or more seats do not exist."
            );
        }


        // -----------------------------------------------------
        // Validate seats
        // -----------------------------------------------------

        for (Seat seat : seats) {

            if (!seat.isActive()) {

                throw new ResourceNotFoundException(
                        "Seat "
                                + seat.getSeatNumber()
                                + " is inactive."
                );
            }

            if (!seat.getBus()
                    .getId()
                    .equals(
                            schedule.getBus()
                                    .getId()
                    )) {

                throw new ResourceNotFoundException(
                        "Seat "
                                + seat.getSeatNumber()
                                + " does not belong to this bus."
                );
            }
        }


        // =====================================================
        // FARE CALCULATION
        // =====================================================

        FareService.FareBreakdown initialFare =
                fareService.calculateFare(
                        seats.size(),
                        BigDecimal.ZERO,
                        schedule.getFare()
                );

        BigDecimal discount =
                BigDecimal.ZERO;

        Offer offer = null;


        // -----------------------------------------------------
        // APPLY OFFER
        // -----------------------------------------------------

        if (offerCode != null && offerCode.trim().length() > 50) {
            throw new BookingException("Offer code is too long.");
        }

        if (offerCode != null &&
                !offerCode.isBlank()) {

            /*
             * Validate offer against
             * current booking base fare.
             */
            offer =
                    offerService.validateOffer(
                            offerCode,
                            initialFare.baseFare()
                    );

            discount =
                    offerService.calculateDiscount(
                            offer,
                            initialFare.baseFare()
                    );
        }


        // -----------------------------------------------------
        // Recalculate final fare
        // -----------------------------------------------------

        FareService.FareBreakdown finalFare =
                fareService.calculateFare(
                        seats.size(),
                        discount,
                        schedule.getFare()
                );


        // =====================================================
        // CREATE BOOKING
        // =====================================================

        Booking booking =
                new Booking();

        booking.setBookingCode(
                generateBookingCode()
        );

        booking.setUser(
                user
        );

        booking.setSchedule(
                schedule
        );

        booking.setPassengerCount(
                seats.size()
        );

        booking.setBaseFare(
                finalFare.baseFare()
        );

        booking.setConvenienceFee(
                finalFare.convenienceFee()
        );

        booking.setDiscount(
                finalFare.discount()
        );

        booking.setTotalAmount(
                finalFare.total()
        );

        booking.setStatus(
                BookingStatus.PENDING
        );

        booking.setBookedAt(
                LocalDateTime.now()
        );

        booking.setOffer(
                offer
        );


        // -----------------------------------------------------
        // Save booking
        // -----------------------------------------------------

        Booking savedBooking =
                bookingRepository.save(
                        booking
                );


        // =====================================================
        // CREATE LOCKED SEATS
        // =====================================================

        for (Seat seat : seats) {

            BookingSeat bookingSeat =
                    new BookingSeat();

            bookingSeat.setBooking(
                    savedBooking
            );

            bookingSeat.setSchedule(
                    schedule
            );

            bookingSeat.setSeat(
                    seat
            );

            bookingSeat.setStatus(
                    SeatStatus.LOCKED
            );

            bookingSeat.setLockedUntil(
                    LocalDateTime.now()
                            .plusMinutes(5)
            );
            bookingSeat.setFare(schedule.getFare());

            bookingSeatRepository.save(
                    bookingSeat
            );
        }


        return savedBooking;
    }


    // =========================================================
    // DUPLICATE BOOKING VALIDATION
    // =========================================================

    private void validateDuplicateBooking(
            Long userId,
            Long scheduleId,
            List<Long> seatIds
    ) {

        boolean duplicate =
                bookingSeatRepository
                        .existsActiveBookingForUserAndSeats(
                                userId,
                                scheduleId,
                                seatIds
                        );

        if (duplicate) {

            throw new IllegalStateException(
                    "You already have an active booking "
                            + "for one or more selected seats."
            );
        }
    }


    // =========================================================
    // GET BOOKING BY ID
    // =========================================================

    @Transactional(readOnly = true)
    public Booking getBooking(
            Long id
    ) {

        if (id == null) {

            throw new ResourceNotFoundException(
                    "Booking ID cannot be null."
            );
        }

        return bookingRepository
                .findBookingDetails(
                        id
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found."
                        )
                );
    }


    // =========================================================
    // GET BOOKING BY CODE
    // =========================================================

    @Transactional(readOnly = true)
    public Booking getByBookingCode(
            String bookingCode
    ) {

        if (bookingCode == null ||
                bookingCode.isBlank()) {

            throw new ResourceNotFoundException(
                    "Booking code is required."
            );
        }

        return bookingRepository
                .findByBookingCodeIgnoreCase(
                        bookingCode
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found."
                        )
                );
    }


    // =========================================================
    // CONFIRM BOOKING
    // =========================================================

    @Transactional
    public Booking confirmBooking(
            Long bookingId
    ) {

        Booking booking =
                getBooking(
                        bookingId
                );


        /*
         * Already confirmed.
         *
         * This is important for duplicate
         * payment gateway callbacks.
         */
        if (booking.getStatus()
                == BookingStatus.CONFIRMED) {

            return booking;
        }


        /*
         * Only PENDING can become CONFIRMED.
         */
        if (booking.getStatus()
                != BookingStatus.PENDING) {

            throw new IllegalStateException(
                    "Only pending bookings can be confirmed."
            );
        }


        // -----------------------------------------------------
        // Get seats
        // -----------------------------------------------------

        List<BookingSeat> bookingSeats =
                bookingSeatRepository
                        .findByBookingId(
                                booking.getId()
                        );

        if (bookingSeats == null ||
                bookingSeats.isEmpty()) {

            throw new IllegalStateException(
                    "No seats found for this booking."
            );
        }


        // -----------------------------------------------------
        // Validate locks
        // -----------------------------------------------------

        LocalDateTime now =
                LocalDateTime.now();

        for (BookingSeat bookingSeat :
                bookingSeats) {

            if (bookingSeat.getStatus()
                    != SeatStatus.LOCKED) {

                throw new IllegalStateException(
                        "One or more seats are no longer locked."
                );
            }

            if (bookingSeat.getLockedUntil()
                    == null ||
                    bookingSeat.getLockedUntil()
                            .isBefore(now)) {

                throw new IllegalStateException(
                        "Seat lock has expired."
                );
            }
        }


        // -----------------------------------------------------
        // Confirm booking
        // -----------------------------------------------------

        booking.setStatus(
                BookingStatus.CONFIRMED
        );

        booking.setConfirmedAt(
                now
        );


        // -----------------------------------------------------
        // LOCKED → BOOKED
        // -----------------------------------------------------

        for (BookingSeat bookingSeat :
                bookingSeats) {

            bookingSeat.setStatus(
                    SeatStatus.BOOKED
            );

            bookingSeat.setLockedUntil(
                    null
            );

            bookingSeatRepository.save(
                    bookingSeat
            );
        }


        return bookingRepository.save(
                booking
        );
    }


    // =========================================================
    // CANCEL BOOKING
    // =========================================================

    @Transactional
    public Booking cancelBooking(
            Long bookingId,
            Long userId,
            String cancellationReason
    ) {

        Booking booking =
                getBooking(
                        bookingId
                );


        // -----------------------------------------------------
        // Ownership
        // -----------------------------------------------------

        if (!booking.getUser()
                .getId()
                .equals(userId)) {

            throw new SecurityException(
                    "You are not allowed to cancel this booking."
            );
        }


        // -----------------------------------------------------
        // Status
        // -----------------------------------------------------

        if (booking.getStatus()
                != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Only confirmed bookings can be cancelled."
            );
        }


        // -----------------------------------------------------
        // Departure date
        // -----------------------------------------------------

        LocalDate departureDate =
                booking.getSchedule()
                        .getDepartureDate();

        if (!departureDate.isAfter(
                LocalDate.now()
        )) {

            throw new IllegalStateException(
                    "Past bookings cannot be cancelled."
            );
        }


        // -----------------------------------------------------
        // Refund
        // -----------------------------------------------------

        BigDecimal refund =
                refundService.calculateRefund(
                        booking
                );


        // -----------------------------------------------------
        // Update booking
        // -----------------------------------------------------

        booking.setStatus(
                BookingStatus.CANCELLED
        );

        booking.setRefundAmount(
                refund
        );

        booking.setCancelledAt(
                LocalDateTime.now()
        );

        booking.setCancellationReason(
                cancellationReason
        );


        // -----------------------------------------------------
        // Release seats
        // -----------------------------------------------------

        releaseBookedSeats(
                booking
        );


        return bookingRepository.save(
                booking
        );
    }


    // =========================================================
    // ADMIN CANCEL BOOKING
    // =========================================================
    @Transactional
    public Booking cancelBookingByAdmin(Long bookingId, String reason) {
        Booking booking=getBooking(bookingId);
        if (booking.getStatus()!=BookingStatus.CONFIRMED && booking.getStatus()!=BookingStatus.PENDING) throw new IllegalStateException("Only pending or confirmed bookings can be cancelled.");
        if (booking.getStatus()==BookingStatus.CONFIRMED) booking.setRefundAmount(refundService.calculateRefund(booking));
        booking.setStatus(BookingStatus.CANCELLED); booking.setCancelledAt(LocalDateTime.now()); booking.setCancellationReason(reason==null||reason.isBlank()?"Cancelled by admin.":reason);
        releaseBookedSeats(booking); return bookingRepository.save(booking);
    }

    // =========================================================
    // SIMPLE CANCEL METHOD
    // =========================================================

    @Transactional
    public Booking cancelBooking(
            Long bookingId,
            Long userId
    ) {

        return cancelBooking(
                bookingId,
                userId,
                "Cancelled by customer."
        );
    }


    // =========================================================
    // RELEASE BOOKED SEATS
    // =========================================================

    private void releaseBookedSeats(
            Booking booking
    ) {

        List<BookingSeat> bookingSeats =
                bookingSeatRepository
                        .findByBookingId(
                                booking.getId()
                        );

        for (BookingSeat bookingSeat :
                bookingSeats) {

            bookingSeat.setStatus(
                    SeatStatus.AVAILABLE
            );

            bookingSeat.setLockedUntil(
                    null
            );

            bookingSeatRepository.save(
                    bookingSeat
            );
        }
    }


    // =========================================================
    // PAYMENT FAILURE
    // =========================================================

    @Transactional
    public void releaseSeatsForPaymentFailure(
            Long bookingId
    ) {

        Booking booking =
                getBooking(
                        bookingId
                );


        /*
         * If already confirmed, don't cancel it.
         */
        if (booking.getStatus()
                == BookingStatus.CONFIRMED) {

            return;
        }


        booking.setStatus(
                BookingStatus.CANCELLED
        );

        booking.setCancellationReason(
                "Payment failed."
        );

        bookingRepository.save(
                booking
        );


        releaseBookedSeats(
                booking
        );
    }


    // =========================================================
    // GENERATE BOOKING CODE
    // =========================================================

    private String generateBookingCode() {

        String code;

        do {

            code =
                    "TN"
                            + System.currentTimeMillis()
                            + randomDigits();

        } while (
                bookingRepository
                        .existsByBookingCode(
                                code
                        )
        );

        return code;
    }


    private String randomDigits() {

        int number =
                (int) (
                        Math.random() * 1000
                );

        return String.format(
                "%03d",
                number
        );
    }
}