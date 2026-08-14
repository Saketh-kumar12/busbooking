package com.tripnest.controller;

import com.tripnest.dto.payment.RazorpayOrderResponse;

import com.tripnest.dto.payment.RazorpayVerifyRequest;
import com.tripnest.entity.Booking;
import com.tripnest.entity.BookingSeat;
import com.tripnest.entity.Passenger;
import com.tripnest.entity.Schedule;
import com.tripnest.entity.Seat;
import com.tripnest.entity.User;
import com.tripnest.enums.Gender;
import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.SeatStatus;
import com.tripnest.payment.MockPaymentGateway;
import com.tripnest.repository.BookingRepository;
import com.tripnest.repository.BookingSeatRepository;
import com.tripnest.repository.ScheduleRepository;
import com.tripnest.service.BookingService;
import com.tripnest.service.CityService;
import com.tripnest.service.PassengerService;
import com.tripnest.service.PaymentService;
import com.tripnest.service.RazorpayService;
import com.tripnest.service.ScheduleService;
import com.tripnest.service.SeatService;
import com.tripnest.service.TicketService;
import com.tripnest.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class BookingController {

    private final ScheduleRepository scheduleRepository;
    private final CityService cityService;
    private final ScheduleService scheduleService;
    private final SeatService seatService;
    private final BookingService bookingService;
    private final PassengerService passengerService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final TicketService ticketService;
    private final RazorpayService razorpayService;
    private final MockPaymentGateway mockPaymentGateway;

    public BookingController(
            ScheduleRepository scheduleRepository,
            CityService cityService,
            ScheduleService scheduleService,
            SeatService seatService,
            BookingService bookingService,
            PassengerService passengerService,
            PaymentService paymentService,
            UserService userService,
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            TicketService ticketService,
            RazorpayService razorpayService,
            MockPaymentGateway mockPaymentGateway) {

        this.scheduleRepository = scheduleRepository;
        this.cityService = cityService;
        this.scheduleService = scheduleService;
        this.seatService = seatService;
        this.bookingService = bookingService;
        this.passengerService = passengerService;
        this.paymentService = paymentService;
        this.userService = userService;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.ticketService = ticketService;
        this.razorpayService = razorpayService;
        this.mockPaymentGateway = mockPaymentGateway;
    }

    
    // ============================================================
    // SEARCH PAGE
    // ============================================================

    @GetMapping("/search")
    public String searchPage(Model model) {

        model.addAttribute(
                "cities",
                cityService.getActiveCities()
        );

        model.addAttribute(
                "today",
                LocalDate.now()
        );

        return "booking/search";
    }

    // ============================================================
    // SEARCH RESULTS
    // ============================================================

    @GetMapping("/search/results")
    public String searchResults(
            @RequestParam Long sourceCityId,
            @RequestParam Long destinationCityId,
            @RequestParam LocalDate travelDate,
            Model model) {

        model.addAttribute(
                "cities",
                cityService.getActiveCities()
        );

        model.addAttribute(
                "schedules",
                scheduleService.searchSchedules(
                        sourceCityId,
                        destinationCityId,
                        travelDate
                )
        );

        model.addAttribute(
                "sourceCityId",
                sourceCityId
        );

        model.addAttribute(
                "destinationCityId",
                destinationCityId
        );

        model.addAttribute(
                "travelDate",
                travelDate
        );

        return "booking/results";
    }

    // ============================================================
    // SEAT SELECTION
    // ============================================================

    @GetMapping({
            "/seats/{scheduleId}",
            "/booking/seats/{scheduleId}"
    })
    public String seats(
            @PathVariable Long scheduleId,
            Model model) {

        Schedule schedule = getScheduleWithDetails(scheduleId);

        List<Seat> seats =
                seatService.getBusSeats(
                        schedule.getBus().getId()
                );

        List<Long> bookedSeatIds =
                bookingSeatRepository
                        .findBookedSeatIdsByScheduleId(scheduleId);

        model.addAttribute(
                "schedule",
                schedule
        );

        model.addAttribute(
                "seats",
                seats
        );

        model.addAttribute(
                "bookedSeatIds",
                bookedSeatIds
        );

        model.addAttribute(
                "enteredOfferCode",
                ""
        );

        return "booking/seats";
    }

    // ============================================================
    // CREATE BOOKING
    // ============================================================

    @PostMapping("/booking/create")
    public String createBooking(
            @RequestParam Long scheduleId,
            @RequestParam(name = "seatIds") List<Long> seatIds,
            @RequestParam(
                    name = "offerCode",
                    required = false
            ) String offerCode,
            Authentication authentication,
            Model model) {

        User user =
                getAuthenticatedUser(authentication);

        try {

            if (seatIds == null || seatIds.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please select at least one seat."
                );
            }

            Booking booking =
                    bookingService.createBooking(
                            user.getId(),
                            scheduleId,
                            seatIds,
                            offerCode
                    );

            return "redirect:/booking/"
                    + booking.getId()
                    + "/passengers";

        } catch (RuntimeException ex) {

            Schedule schedule =
                    getScheduleWithDetails(scheduleId);

            model.addAttribute(
                    "schedule",
                    schedule
            );

            model.addAttribute(
                    "seats",
                    seatService.getBusSeats(
                            schedule.getBus().getId()
                    )
            );

            model.addAttribute(
                    "bookedSeatIds",
                    bookingSeatRepository
                            .findByScheduleIdAndStatus(
                                    scheduleId,
                                    SeatStatus.BOOKED
                            )
                            .stream()
                            .map(bs -> bs.getSeat().getId())
                            .toList()
            );

            model.addAttribute(
                    "error",
                    ex.getMessage()
            );

            model.addAttribute(
                    "enteredOfferCode",
                    offerCode
            );

            return "booking/seats";
        }
    }

    // ============================================================
    // PASSENGER DETAILS PAGE
    // ============================================================

    @GetMapping("/booking/{bookingId}/passengers")
    public String passengers(
            @PathVariable Long bookingId,
            Authentication authentication,
            Model model) {

        Booking booking =
                bookingService.getBooking(bookingId);

        requireOwner(
                booking,
                authentication
        );

        List<BookingSeat> seats =
                bookingSeatRepository
                        .findByBookingIdWithSeat(bookingId);

        model.addAttribute(
                "booking",
                booking
        );

        model.addAttribute(
                "seats",
                seats
        );

        model.addAttribute(
                "genders",
                Gender.values()
        );

        return "booking/passengers";
    }

    // ============================================================
    // SAVE PASSENGER DETAILS
    // ============================================================

    @PostMapping("/booking/{bookingId}/passengers")
    public String savePassengers(
            @PathVariable Long bookingId,
            @RequestParam("seatId") List<Long> seatIds,
            @RequestParam("fullName") List<String> names,
            @RequestParam("age") List<Integer> ages,
            @RequestParam("gender") List<Gender> genders,
            @RequestParam("mobile") List<String> mobiles,
            @RequestParam(
                    value = "email",
                    required = false
            ) List<String> emails,
            Authentication authentication) {

        Booking booking =
                bookingService.getBooking(bookingId);

        requireOwner(
                booking,
                authentication
        );

        // --------------------------------------------------------
        // Validate collections
        // --------------------------------------------------------

        if (seatIds == null || seatIds.isEmpty()) {

            throw new IllegalArgumentException(
                    "Passenger details are required for all selected seats."
            );
        }

        if (names == null
                || ages == null
                || genders == null
                || mobiles == null) {

            throw new IllegalArgumentException(
                    "Passenger details are incomplete."
            );
        }

        if (names.size() != seatIds.size()
                || ages.size() != seatIds.size()
                || genders.size() != seatIds.size()
                || mobiles.size() != seatIds.size()) {

            throw new IllegalArgumentException(
                    "Passenger details are incomplete. "
                            + "Please fill every passenger row."
            );
        }

        // --------------------------------------------------------
        // Validate passengers
        // --------------------------------------------------------

        for (int i = 0; i < seatIds.size(); i++) {

            String name =
                    names.get(i) == null
                            ? ""
                            : names.get(i).trim();

            String mobile =
                    mobiles.get(i) == null
                            ? ""
                            : mobiles.get(i).trim();

            Integer age =
                    ages.get(i);

            Gender gender =
                    genders.get(i);

            // Name
            if (name.length() < 2
                    || name.length() > 100) {

                throw new IllegalArgumentException(
                        "Passenger name must contain "
                                + "2 to 100 characters."
                );
            }

            // Age
            if (age == null
                    || age < 1
                    || age > 120) {

                throw new IllegalArgumentException(
                        "Passenger age must be between "
                                + "1 and 120."
                );
            }

            // Gender
            if (gender == null) {

                throw new IllegalArgumentException(
                        "Passenger gender is required."
                );
            }

            // Mobile
            if (!mobile.matches(
                    "^[0-9+ -]{10,20}$")) {

                throw new IllegalArgumentException(
                        "Enter a valid passenger mobile number."
                );
            }

            // Email
            if (emails != null
                    && emails.size() > i
                    && emails.get(i) != null
                    && !emails.get(i).isBlank()) {

                String email =
                        emails.get(i).trim();

                if (!email.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                    throw new IllegalArgumentException(
                            "Enter a valid passenger email address."
                    );
                }
            }
        }

        // --------------------------------------------------------
        // Passenger count
        // --------------------------------------------------------

        if (seatIds.size()
                != booking.getPassengerCount()) {

            throw new IllegalArgumentException(
                    "Passenger count must match "
                            + "the number of selected seats."
            );
        }

        // --------------------------------------------------------
        // Save passengers
        // --------------------------------------------------------

        for (int i = 0; i < seatIds.size(); i++) {

            BookingSeat bookingSeat =
                    bookingSeatRepository
                            .findByIdAndBookingId(
                                    seatIds.get(i),
                                    bookingId
                            )
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Invalid booking seat selected."
                                    )
                            );

            Passenger passenger =
                    new Passenger();

            passenger.setBookingSeat(
                    bookingSeat
            );

            passenger.setFullName(
                    names.get(i).trim()
            );

            passenger.setAge(
                    ages.get(i)
            );

            passenger.setGender(
                    genders.get(i)
            );

            passenger.setMobileNumber(
                    mobiles.get(i).trim()
            );

            if (emails != null
                    && emails.size() > i
                    && emails.get(i) != null
                    && !emails.get(i).isBlank()) {

                passenger.setEmail(
                        emails.get(i).trim()
                );

            } else {

                passenger.setEmail(null);
            }

            passengerService.addPassenger(
                    bookingId,
                    passenger
            );
        }

        return "redirect:/payment/" + bookingId;
    }

    // ============================================================
    // PAYMENT PAGE
    // ============================================================

    @GetMapping("/payment/{bookingId}")
    public String payment(
            @PathVariable Long bookingId,
            Authentication authentication,
            Model model) {

        Booking booking =
                bookingService.getBooking(bookingId);

        requireOwner(
                booking,
                authentication
        );

        model.addAttribute(
                "booking",
                booking
        );

        model.addAttribute(
                "paymentMethods",
                PaymentMethod.values()
        );

        return "booking/payment";
    }

    // ============================================================
    // MOCK PAYMENT - CREATE
    // ============================================================

    @PostMapping("/payment/{bookingId}/mock/create")
    @ResponseBody
    public Map<String, Object> createMockPayment(
            @PathVariable Long bookingId,
            @RequestParam PaymentMethod paymentMethod,
            Authentication authentication) {

        Booking booking =
                bookingService.getBooking(bookingId);

        requireOwner(
                booking,
                authentication
        );

        var payment =
                mockPaymentGateway.createPayment(
                        booking,
                        paymentMethod
                );

        return Map.of(
                "success", true,
                "paymentId", payment.getId(),
                "internalPaymentId", payment.getPaymentId(),
                "amount", payment.getAmount(),
                "status", payment.getPaymentStatus().name()
        );
    }

    // ============================================================
    // MOCK PAYMENT - SUCCESS
    // ============================================================

    @PostMapping("/payment/mock/{paymentId}/success")
    @ResponseBody
    public Map<String, Object> simulateMockSuccess(
            @PathVariable Long paymentId,
            Authentication authentication) {

        var payment =
                paymentService.getPayment(paymentId);

        requireOwner(
                payment.getBooking(),
                authentication
        );

        var completed =
                mockPaymentGateway.simulateSuccess(
                        payment
                );

        return Map.of(
                "success", true,
                "paymentId", completed.getId(),
                "bookingId", completed.getBooking().getId(),
                "redirect",
                "/booking/"
                        + completed.getBooking().getId()
                        + "/confirmation"
        );
    }

    // ============================================================
    // MOCK PAYMENT - FAILURE
    // ============================================================

    @PostMapping("/payment/mock/{paymentId}/fail")
    @ResponseBody
    public Map<String, Object> simulateMockFailure(
            @PathVariable Long paymentId,
            @RequestParam(
                    defaultValue = "Simulated payment failure"
            ) String reason,
            Authentication authentication) {

        var payment =
                paymentService.getPayment(paymentId);

        requireOwner(
                payment.getBooking(),
                authentication
        );

        var failed =
                mockPaymentGateway.simulateFailure(
                        payment,
                        reason
                );

        return Map.of(
                "success", false,
                "paymentId", failed.getId(),
                "status", failed.getPaymentStatus().name(),
                "message",
                failed.getFailureReason() == null
                        ? "Payment failed"
                        : failed.getFailureReason()
        );
    }

    // ============================================================
    // RAZORPAY - CREATE ORDER
    // ============================================================

    @PostMapping("/payment/{bookingId}/create-order")
    @ResponseBody
    public RazorpayOrderResponse createRazorpayOrder(
            @PathVariable Long bookingId,
            Authentication authentication) {

        Booking booking =
                bookingService.getBooking(bookingId);

        requireOwner(
                booking,
                authentication
        );

        return razorpayService
                .createOrReuseOrder(booking);
    }

    // ============================================================
    // RAZORPAY - VERIFY PAYMENT
    // ============================================================

    @PostMapping("/payment/razorpay/verify")
    @ResponseBody
    public Map<String, Object> verifyRazorpayPayment(
            @Valid
            @RequestBody RazorpayVerifyRequest request,
            Authentication authentication) {

        var payment =
                paymentService.getPayment(
                        request.getPaymentId()
                );

        requireOwner(
                payment.getBooking(),
                authentication
        );

        razorpayService.verifyCheckoutSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );

        return Map.of(
                "success", true,
                "bookingId",
                payment.getBooking().getId(),
                "redirect",
                "/booking/"
                        + payment.getBooking().getId()
                        + "/confirmation"
        );
    }

    // ============================================================
    // BOOKING CONFIRMATION
    // ============================================================

    @GetMapping("/booking/{bookingId}/confirmation")
    public String confirmation(
            @PathVariable Long bookingId,
            Authentication authentication,
            Model model) {

        Booking booking =
                bookingService.getBooking(bookingId);

        requireOwner(
                booking,
                authentication
        );

        model.addAttribute(
                "booking",
                booking
        );

        return "booking/confirmation";
    }

    // ============================================================
    // MY BOOKINGS
    // ============================================================

    @GetMapping("/my-bookings")
    public String myBookings(
            Authentication authentication,
            Model model) {

        User user =
                getAuthenticatedUser(authentication);

        List<Booking> bookings =
                bookingRepository
                        .findBookingsForUserWithScheduleDetails(
                                user.getId()
                        );

        model.addAttribute(
                "bookings",
                bookings
        );

        return "booking/my-bookings";
    }

    // ============================================================
    // BOOKING DETAILS
    // ============================================================

    @GetMapping("/my-bookings/{bookingId}")
    public String bookingDetails(
            @PathVariable Long bookingId,
            Authentication authentication,
            Model model) {

        Booking booking =
                bookingService.getBooking(
                        bookingId
                );

        requireOwner(
                booking,
                authentication
        );

        model.addAttribute(
                "booking",
                booking
        );

        model.addAttribute(
                "passengers",
                passengerService.getBookingPassengers(
                        bookingId
                )
        );

        return "booking/details";
    }

    // ============================================================
    // TICKET PAGE
    // ============================================================

    @GetMapping("/my-bookings/{bookingId}/ticket")
    public String ticket(
            @PathVariable Long bookingId,
            Authentication authentication,
            Model model) {

        Booking booking =
                bookingService.getBooking(
                        bookingId
                );

        requireOwner(
                booking,
                authentication
        );

        validateTicketAvailability(booking);

        model.addAttribute(
                "booking",
                booking
        );

        model.addAttribute(
                "passengers",
                passengerService.getBookingPassengers(
                        bookingId
                )
        );

        return "booking/ticket";
    }

    // ============================================================
    // DOWNLOAD PDF TICKET
    // ============================================================

    @GetMapping(
            value = "/my-bookings/{bookingId}/ticket/download",
            produces = "application/pdf"
    )
    public ResponseEntity<byte[]> downloadTicket(
            @PathVariable Long bookingId,
            Authentication authentication) {

        Booking booking =
                bookingService.getBooking(
                        bookingId
                );

        requireOwner(
                booking,
                authentication
        );

        validateTicketAvailability(booking);

        byte[] pdf =
                ticketService.generateTicketPdf(
                        booking
                );

        String filename =
                "TripNest-E-Ticket-"
                        + booking.getBookingCode()
                        + ".pdf";

        return ResponseEntity.ok()

                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + filename
                                + "\""
                )

                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store, no-cache, must-revalidate"
                )

                .contentType(
                        MediaType.APPLICATION_PDF
                )

                .contentLength(
                        pdf.length
                )

                .body(pdf);
    }

    // ============================================================
    // TICKET HTML
    // ============================================================

    @GetMapping("/my-bookings/{bookingId}/ticket/html")
    @ResponseBody
    public String ticketHtml(
            @PathVariable Long bookingId,
            Authentication authentication) {

        Booking booking =
                bookingService.getBooking(
                        bookingId
                );

        requireOwner(
                booking,
                authentication
        );

        validateTicketAvailability(booking);

        return ticketService.generateTicketHtml(
                booking
        );
    }

    // ============================================================
    // CANCEL BOOKING
    // ============================================================

    @PostMapping("/my-bookings/{bookingId}/cancel")
    public String cancel(
            @PathVariable Long bookingId,
            @RequestParam(
                    required = false
            ) String reason,
            Authentication authentication,
            Model model) {

        User user =
                getAuthenticatedUser(authentication);

        try {

            bookingService.cancelBooking(
                    bookingId,
                    user.getId(),
                    reason
            );

            return "redirect:/my-bookings?cancelled=true";

        } catch (RuntimeException ex) {

            model.addAttribute(
                    "error",
                    ex.getMessage()
            );

            return myBookings(
                    authentication,
                    model
            );
        }
    }

    // ============================================================
    // HELPER - LOAD SCHEDULE WITH DETAILS
    // ============================================================

    private Schedule getScheduleWithDetails(
            Long scheduleId) {

        return scheduleRepository
                .findByIdWithDetails(scheduleId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Schedule not found: "
                                        + scheduleId
                        )
                );
    }

    // ============================================================
    // HELPER - AUTHENTICATED USER
    // ============================================================

    private User getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()) {

            throw new AccessDeniedException(
                    "User authentication is required."
            );
        }

        return userService.getUserByEmail(
                authentication.getName()
        );
    }

    // ============================================================
    // HELPER - OWNER AUTHORIZATION
    // ============================================================

    private void requireOwner(
            Booking booking,
            Authentication authentication) {

        if (booking == null) {

            throw new AccessDeniedException(
                    "Booking not found."
            );
        }

        User currentUser =
                getAuthenticatedUser(
                        authentication
                );

        if (booking.getUser() == null
                || booking.getUser().getId() == null
                || currentUser.getId() == null
                || !booking.getUser()
                        .getId()
                        .equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "You are not allowed to access this booking."
            );
        }
    }

    // ============================================================
    // HELPER - TICKET VALIDATION
    // ============================================================

    private void validateTicketAvailability(
            Booking booking) {

        if (booking.getTicketNumber() == null
                || booking.getTicketNumber().isBlank()) {

            throw new IllegalStateException(
                    "Ticket is available only "
                            + "after payment confirmation."
            );
        }
    }
}