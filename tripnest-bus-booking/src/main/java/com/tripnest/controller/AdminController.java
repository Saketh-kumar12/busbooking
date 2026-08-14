package com.tripnest.controller;

import com.tripnest.entity.Bus;
import com.tripnest.enums.BusStatus;
import com.tripnest.enums.BusType;
import com.tripnest.enums.DiscountType;
import com.tripnest.enums.ScheduleStatus;
import com.tripnest.repository.BookingRepository;
import com.tripnest.repository.BusRepository;
import com.tripnest.repository.CityRepository;
import com.tripnest.repository.RouteRepository;
import com.tripnest.repository.ScheduleRepository;
import com.tripnest.service.AnalyticsService;
import com.tripnest.service.BookingService;
import com.tripnest.service.BusService;
import com.tripnest.service.CityService;
import com.tripnest.service.OfferService;
import com.tripnest.service.RouteService;
import com.tripnest.service.ScheduleService;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final BusRepository busRepository;
    private final CityRepository cityRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final BookingRepository bookingRepository;

    private final BusService busService;
    private final CityService cityService;
    private final RouteService routeService;
    private final ScheduleService scheduleService;
    private final BookingService bookingService;
    private final AnalyticsService analyticsService;
    private final OfferService offerService;

    public AdminController(
            BusRepository busRepository,
            CityRepository cityRepository,
            RouteRepository routeRepository,
            ScheduleRepository scheduleRepository,
            BookingRepository bookingRepository,
            BusService busService,
            CityService cityService,
            RouteService routeService,
            ScheduleService scheduleService,
            BookingService bookingService,
            AnalyticsService analyticsService,
            OfferService offerService) {

        this.busRepository = busRepository;
        this.cityRepository = cityRepository;
        this.routeRepository = routeRepository;
        this.scheduleRepository = scheduleRepository;
        this.bookingRepository = bookingRepository;
        this.busService = busService;
        this.cityService = cityService;
        this.routeService = routeService;
        this.scheduleService = scheduleService;
        this.bookingService = bookingService;
        this.analyticsService = analyticsService;
        this.offerService = offerService;
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        LocalDate today = LocalDate.now();

        LocalDate monthStart =
                today.withDayOfMonth(1);

        LocalDateTime from =
                monthStart.atStartOfDay();

        LocalDateTime to =
                today.plusDays(1)
                        .atStartOfDay();

        model.addAttribute(
                "summary",
                analyticsService.summary(from, to)
        );

        model.addAttribute(
                "topRoutes",
                analyticsService.topRoutes()
        );

        model.addAttribute(
                "topBuses",
                analyticsService.topBuses()
        );

        model.addAttribute(
                "dailyTrend",
                analyticsService.dailyTrend(from, to)
        );

        return "admin/dashboard";
    }

    // =========================================================
    // ANALYTICS
    // =========================================================

    @GetMapping("/analytics")
    public String analytics(
            Model model,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {

        LocalDate start =
                from == null
                        ? LocalDate.now().withDayOfMonth(1)
                        : from;

        LocalDate end =
                to == null
                        ? LocalDate.now()
                        : to;

        /*
         * Automatically correct reversed dates.
         */
        if (end.isBefore(start)) {

            LocalDate temp = start;
            start = end;
            end = temp;
        }

        LocalDateTime fromDate =
                start.atStartOfDay();

        LocalDateTime toDate =
                end.plusDays(1)
                        .atStartOfDay();

        model.addAttribute("from", start);
        model.addAttribute("to", end);

        model.addAttribute(
                "summary",
                analyticsService.summary(
                        fromDate,
                        toDate
                )
        );

        model.addAttribute(
                "dailyTrend",
                analyticsService.dailyTrend(
                        fromDate,
                        toDate
                )
        );

        /*
         * Last 12 months including the selected month.
         */
        LocalDateTime monthlyFrom =
                fromDate
                        .minusMonths(11)
                        .withDayOfMonth(1);

        model.addAttribute(
                "monthlyTrend",
                analyticsService.monthlyTrend(
                        monthlyFrom,
                        toDate
                )
        );

        model.addAttribute(
                "topRoutes",
                analyticsService.topRoutes()
        );

        model.addAttribute(
                "topBuses",
                analyticsService.topBuses()
        );

        return "admin/analytics";
    }

    // =========================================================
    // CITIES
    // =========================================================

    @GetMapping("/cities")
    public String cities(Model model) {

        model.addAttribute(
                "cities",
                cityRepository.findAll()
        );

        return "admin/cities";
    }

    @PostMapping("/cities")
    public String createCity(
            @RequestParam String name,
            @RequestParam String state) {

        cityService.createCity(
                name.trim(),
                state.trim()
        );

        return "redirect:/admin/cities";
    }

    @PostMapping("/cities/{id}/status")
    public String cityStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        cityService.changeStatus(
                id,
                active
        );

        return "redirect:/admin/cities";
    }

    // =========================================================
    // ROUTES
    // =========================================================

    @GetMapping("/routes")
    public String routes(Model model) {

        model.addAttribute(
                "routes",
                routeRepository.findAllWithCities()
        );

        model.addAttribute(
                "cities",
                cityService.getActiveCities()
        );

        return "admin/routes";
    }

    @PostMapping("/routes")
    public String createRoute(
            @RequestParam Long sourceCityId,
            @RequestParam Long destinationCityId,
            @RequestParam BigDecimal distance,
            @RequestParam String duration) {

        routeService.createRoute(
                sourceCityId,
                destinationCityId,
                distance,
                duration
        );

        return "redirect:/admin/routes";
    }

    @PostMapping("/routes/{id}/status")
    public String routeStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        routeService.changeStatus(
                id,
                active
        );

        return "redirect:/admin/routes";
    }

    // =========================================================
    // BUSES
    // =========================================================

    @GetMapping("/buses")
    public String buses(Model model) {

        model.addAttribute(
                "buses",
                busRepository.findAll()
        );

        model.addAttribute(
                "busTypes",
                BusType.values()
        );

        model.addAttribute(
                "busStatuses",
                BusStatus.values()
        );

        return "admin/buses";
    }

    @PostMapping("/buses")
    public String createBus(
            @RequestParam String busNumber,
            @RequestParam String busName,
            @RequestParam String operatorName,
            @RequestParam BusType busType,
            @RequestParam Integer totalSeats,
            @RequestParam(required = false) String amenities) {

        Bus bus = new Bus();

        bus.setBusNumber(
                busNumber.trim()
        );

        bus.setBusName(
                busName.trim()
        );

        bus.setOperatorName(
                operatorName.trim()
        );

        bus.setBusType(busType);
        bus.setTotalSeats(totalSeats);
        bus.setAmenities(amenities);

        busService.createBus(bus);

        return "redirect:/admin/buses";
    }

    @PostMapping("/buses/{id}/status")
    public String busStatus(
            @PathVariable Long id,
            @RequestParam BusStatus status) {

        busService.changeStatus(
                id,
                status
        );

        return "redirect:/admin/buses";
    }

    @PostMapping("/buses/{id}/seats")
    public String generateSeats(
            @PathVariable Long id) {

        busService.generateSeats(id);

        return "redirect:/admin/buses";
    }

    // =========================================================
    // SCHEDULES
    // =========================================================

    @GetMapping("/schedules")
    public String schedules(Model model) {

        model.addAttribute(
                "schedules",
                scheduleRepository.findAllWithDetails()
        );

        model.addAttribute(
                "buses",
                busRepository.findAll()
        );

        model.addAttribute(
                "routes",
                routeRepository.findAllWithCities()
        );

        model.addAttribute(
                "scheduleStatuses",
                ScheduleStatus.values()
        );

        return "admin/schedules";
    }

    @PostMapping("/schedules")
    public String createSchedule(
            @RequestParam Long busId,
            @RequestParam Long routeId,
            @RequestParam LocalDate departureDate,
            @RequestParam LocalTime departureTime,
            @RequestParam LocalTime arrivalTime,
            @RequestParam BigDecimal fare) {

        scheduleService.createSchedule(
                busId,
                routeId,
                departureDate,
                departureTime,
                arrivalTime,
                fare
        );

        return "redirect:/admin/schedules";
    }

    @PostMapping("/schedules/{id}/status")
    public String scheduleStatus(
            @PathVariable Long id,
            @RequestParam ScheduleStatus status) {

        scheduleService.updateStatus(
                id,
                status
        );

        return "redirect:/admin/schedules";
    }

    @PostMapping("/schedules/{id}/fare")
    public String scheduleFare(
            @PathVariable Long id,
            @RequestParam BigDecimal fare) {

        scheduleService.updateFare(
                id,
                fare
        );

        return "redirect:/admin/schedules";
    }

    // =========================================================
    // OFFERS
    // =========================================================

    @GetMapping("/offers")
    public String offers(Model model) {

        model.addAttribute(
                "offers",
                offerService.findAll()
        );

        model.addAttribute(
                "discountTypes",
                DiscountType.values()
        );

        model.addAttribute(
                "now",
                LocalDateTime.now()
        );

        return "admin/offers";
    }

    @PostMapping("/offers")
    public String createOffer(
            @RequestParam String code,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam DiscountType discountType,
            @RequestParam BigDecimal discountValue,
            @RequestParam BigDecimal minimumAmount,
            @RequestParam(required = false) BigDecimal maximumDiscount,
            @RequestParam LocalDateTime validFrom,
            @RequestParam LocalDateTime validTo,
            @RequestParam(required = false) Integer usageLimit) {

        offerService.createOffer(
                code,
                title,
                description,
                discountType,
                discountValue,
                minimumAmount,
                maximumDiscount,
                validFrom,
                validTo,
                usageLimit
        );

        return "redirect:/admin/offers";
    }

    @PostMapping("/offers/{id}/update")
    public String updateOffer(
            @PathVariable Long id,
            @RequestParam String code,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam DiscountType discountType,
            @RequestParam BigDecimal discountValue,
            @RequestParam BigDecimal minimumAmount,
            @RequestParam(required = false) BigDecimal maximumDiscount,
            @RequestParam LocalDateTime validFrom,
            @RequestParam LocalDateTime validTo,
            @RequestParam(required = false) Integer usageLimit) {

        offerService.updateOffer(
                id,
                code,
                title,
                description,
                discountType,
                discountValue,
                minimumAmount,
                maximumDiscount,
                validFrom,
                validTo,
                usageLimit
        );

        return "redirect:/admin/offers";
    }

    @GetMapping("/offers/{id}/edit")
    public String editOffer(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "offer",
                offerService.getById(id)
        );

        model.addAttribute(
                "discountTypes",
                DiscountType.values()
        );

        return "admin/offer-edit";
    }

    @PostMapping("/offers/{id}/status")
    public String offerStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {

        offerService.changeStatus(
                id,
                active
        );

        return "redirect:/admin/offers";
    }

    // =========================================================
    // BOOKINGS
    // =========================================================

    @GetMapping("/bookings")
    public String bookings(
            Model model,
            @RequestParam(required = false) String keyword) {

        if (keyword == null || keyword.isBlank()) {

            model.addAttribute(
                    "bookings",
                    bookingRepository.findAll(
                            Sort.by(
                                    Sort.Direction.DESC,
                                    "createdAt"
                            )
                    )
            );

        } else {

            model.addAttribute(
                    "bookings",
                    bookingRepository
                            .searchBookings(
                                    keyword.trim(),
                                    PageRequest.of(
                                            0,
                                            100
                                    )
                            )
                            .getContent()
            );
        }

        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {

        bookingService.cancelBookingByAdmin(
                id,
                reason
        );

        return "redirect:/admin/bookings";
    }
}