package com.tripnest.service;

import com.tripnest.dto.analytics.AnalyticsSummary;
import com.tripnest.dto.analytics.BusPerformance;
import com.tripnest.dto.analytics.RoutePerformance;
import com.tripnest.dto.analytics.TrendPoint;
import com.tripnest.entity.Bus;
import com.tripnest.entity.Route;
import com.tripnest.enums.BookingStatus;
import com.tripnest.enums.BusStatus;
import com.tripnest.enums.ScheduleStatus;
import com.tripnest.repository.BookingRepository;
import com.tripnest.repository.BookingSeatRepository;
import com.tripnest.repository.BusRepository;
import com.tripnest.repository.RouteRepository;
import com.tripnest.repository.ScheduleRepository;
import com.tripnest.repository.UserRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final BusRepository busRepository;
    private final RouteRepository routeRepository;
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;

    public AnalyticsService(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            BusRepository busRepository,
            RouteRepository routeRepository,
            ScheduleRepository scheduleRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.busRepository = busRepository;
        this.routeRepository = routeRepository;
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // SUMMARY
    // =========================================================

    public AnalyticsSummary summary(
            LocalDateTime from,
            LocalDateTime to) {

        long total =
                bookingRepository
                        .findBookingsBetween(
                                from,
                                to,
                                PageRequest.of(0, 1)
                        )
                        .getTotalElements();

        long confirmed =
                bookingRepository
                        .countBookingsByStatusAndDateRange(
                                BookingStatus.CONFIRMED,
                                from,
                                to
                        );

        long cancelled =
                bookingRepository
                        .countBookingsByStatusAndDateRange(
                                BookingStatus.CANCELLED,
                                from,
                                to
                        );

        long pending =
                bookingRepository
                        .countBookingsByStatusAndDateRange(
                                BookingStatus.PENDING,
                                from,
                                to
                        );

        BigDecimal revenue =
                toBigDecimal(
                        bookingRepository.calculateRevenue(
                                from,
                                to
                        )
                );

        long activeBuses =
                busRepository.countByStatus(
                        BusStatus.ACTIVE
                );

        long activeSchedules =
                scheduleRepository.countByStatus(
                        ScheduleStatus.SCHEDULED
                );

        long bookedSeats =
                bookingSeatRepository.countBookedSeatsBetween(
                        from,
                        to
                );

        long capacity =
                bookingSeatRepository.countCapacityBetweenDates(
                        from.toLocalDate(),
                        to.toLocalDate()
                );

        double utilization =
                calculatePercentage(
                        bookedSeats,
                        capacity
                );

        return new AnalyticsSummary(
                total,
                confirmed,
                cancelled,
                pending,
                revenue,
                userRepository.count(),
                activeBuses,
                activeSchedules,
                utilization
        );
    }

    // =========================================================
    // DAILY TREND
    // =========================================================

    public List<TrendPoint> dailyTrend(
            LocalDateTime from,
            LocalDateTime to) {

        List<TrendPoint> result =
                new ArrayList<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM");

        List<Object[]> rows =
                bookingRepository.findDailyRevenue(
                        from,
                        to
                );

        if (rows == null || rows.isEmpty()) {
            return result;
        }

        for (Object[] row : rows) {

            if (row == null || row.length < 3) {
                continue;
            }

            LocalDate date =
                    toLocalDate(row[0]);

            if (date == null) {
                continue;
            }

            long bookings =
                    toLong(row[1]);

            BigDecimal revenue =
                    toBigDecimal(row[2]);

            result.add(
                    new TrendPoint(
                            date.format(formatter),
                            bookings,
                            revenue
                    )
            );
        }

        return result;
    }

    // =========================================================
    // MONTHLY TREND
    // =========================================================

    public List<TrendPoint> monthlyTrend(
            LocalDateTime from,
            LocalDateTime to) {

        List<TrendPoint> result =
                new ArrayList<>();

        List<Object[]> rows =
                bookingRepository.findMonthlyRevenue(
                        from,
                        to
                );

        if (rows == null || rows.isEmpty()) {
            return result;
        }

        for (Object[] row : rows) {

            if (row == null || row.length < 4) {
                continue;
            }

            int month =
                    toInt(row[0]);

            int year =
                    toInt(row[1]);

            long bookings =
                    toLong(row[2]);

            BigDecimal revenue =
                    toBigDecimal(row[3]);

            /*
             * Protect against invalid database values.
             */
            if (month < 1 || month > 12) {
                continue;
            }

            if (year < 1) {
                continue;
            }

            YearMonth yearMonth =
                    YearMonth.of(year, month);

            result.add(
                    new TrendPoint(
                            yearMonth.toString(),
                            bookings,
                            revenue
                    )
            );
        }

        return result;
    }

    // =========================================================
    // TOP ROUTES
    // =========================================================

    public List<RoutePerformance> topRoutes() {

        List<RoutePerformance> result =
                new ArrayList<>();

        List<Object[]> rows =
                bookingRepository.findPopularRoutes();

        if (rows == null || rows.isEmpty()) {
            return result;
        }

        for (Object[] row : rows) {

            if (row == null || row.length < 3) {
                continue;
            }

            Long routeId =
                    toLongNullable(row[0]);

            if (routeId == null) {
                continue;
            }

            /*
             * IMPORTANT:
             *
             * Do NOT use routeRepository.findById()
             * here because sourceCity/destinationCity
             * may be lazy.
             *
             * Use the fetch-join query.
             */
            Route route =
                    routeRepository
                            .findByIdWithCities(routeId)
                            .orElse(null);

            if (route == null) {
                continue;
            }

            if (route.getSourceCity() == null ||
                route.getDestinationCity() == null) {
                continue;
            }

            String source =
                    route.getSourceCity().getName();

            String destination =
                    route.getDestinationCity().getName();

            String routeName =
                    source + " → " + destination;

            long bookings =
                    toLong(row[1]);

            BigDecimal revenue =
                    toBigDecimal(row[2]);

            result.add(
                    new RoutePerformance(
                            routeName,
                            bookings,
                            revenue
                    )
            );

            if (result.size() >= 10) {
                break;
            }
        }

        return result;
    }

    // =========================================================
    // TOP BUSES
    // =========================================================

    public List<BusPerformance> topBuses() {

        List<BusPerformance> result =
                new ArrayList<>();

        List<Object[]> rows =
                bookingRepository.findBusBookingStatistics();

        if (rows == null || rows.isEmpty()) {
            return result;
        }

        /*
         * Use current/overall capacity calculation.
         *
         * Since topBuses() itself has no date filter,
         * capacity is calculated for all non-cancelled
         * schedules having this bus.
         */
        for (Object[] row : rows) {

            if (row == null || row.length < 3) {
                continue;
            }

            Long busId =
                    toLongNullable(row[0]);

            if (busId == null) {
                continue;
            }

            Bus bus =
                    busRepository
                            .findById(busId)
                            .orElse(null);

            if (bus == null) {
                continue;
            }

            long bookings =
                    toLong(row[1]);

            BigDecimal revenue =
                    toBigDecimal(row[2]);

            long bookedSeats =
                    bookingSeatRepository
                            .countBookedSeatsForBus(
                                    busId
                            );

            /*
             * We cannot safely derive capacity by multiplying
             * capacity by number of bookings.
             *
             * Use the schedule-based query instead.
             */
            long capacity =
                    bookingSeatRepository
                            .countTotalCapacityForBus(busId);

            double utilization =
                    calculatePercentage(
                            bookedSeats,
                            capacity
                    );

            String busName =
                    safe(bus.getBusNumber())
                    + " - "
                    + safe(bus.getBusName());

            result.add(
                    new BusPerformance(
                            busName,
                            bookings,
                            revenue,
                            utilization
                    )
            );

            if (result.size() >= 10) {
                break;
            }
        }

        return result;
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private BigDecimal toBigDecimal(Object value) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }

        if (value instanceof Number) {
            return BigDecimal.valueOf(
                    ((Number) value).doubleValue()
            );
        }

        try {
            return new BigDecimal(
                    value.toString()
            );
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private long toLong(Object value) {

        if (value == null) {
            return 0L;
        }

        if (value instanceof Number) {
            return ((Number) value).longValue();
        }

        try {
            return Long.parseLong(
                    value.toString()
            );
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private Long toLongNullable(Object value) {

        if (value == null) {
            return null;
        }

        if (value instanceof Number) {
            return ((Number) value).longValue();
        }

        try {
            return Long.parseLong(
                    value.toString()
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int toInt(Object value) {

        if (value == null) {
            return 0;
        }

        if (value instanceof Number) {
            return ((Number) value).intValue();
        }

        try {
            return Integer.parseInt(
                    value.toString()
            );
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private LocalDate toLocalDate(Object value) {

        if (value == null) {
            return null;
        }

        if (value instanceof Date) {
            return ((Date) value).toLocalDate();
        }

        if (value instanceof Timestamp) {
            return ((Timestamp) value)
                    .toLocalDateTime()
                    .toLocalDate();
        }

        if (value instanceof LocalDate) {
            return (LocalDate) value;
        }

        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value)
                    .toLocalDate();
        }

        try {
            return LocalDate.parse(
                    value.toString()
            );
        } catch (Exception e) {
            return null;
        }
    }

    private double calculatePercentage(
            long numerator,
            long denominator) {

        if (denominator <= 0) {
            return 0.0;
        }

        double value =
                (numerator * 100.0)
                / denominator;

        return round(value);
    }

    private double round(double value) {

        return BigDecimal
                .valueOf(value)
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                )
                .doubleValue();
    }

    private String safe(String value) {

        return value == null
                ? ""
                : value;
    }
}