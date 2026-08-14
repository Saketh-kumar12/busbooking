package com.tripnest.repository;

import com.tripnest.entity.Booking;
import com.tripnest.enums.BookingStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository
        extends JpaRepository<Booking, Long>,
                JpaSpecificationExecutor<Booking> {


    // =========================================================
    // USER BOOKINGS
    // =========================================================

    @Query("""
        SELECT DISTINCT b
        FROM Booking b
        JOIN FETCH b.schedule s
        JOIN FETCH s.route r
        JOIN FETCH r.sourceCity sourceCity
        JOIN FETCH r.destinationCity destinationCity
        WHERE b.user.id = :userId
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findBookingsForUserWithScheduleDetails(
            @Param("userId") Long userId
    );

    Optional<Booking> findByBookingCodeIgnoreCase(
            String bookingCode
    );

    @Query("""
        SELECT DISTINCT b
        FROM Booking b
        JOIN FETCH b.schedule s
        JOIN FETCH s.route r
        JOIN FETCH r.sourceCity source
        JOIN FETCH r.destinationCity destination
        WHERE b.user.id = :userId
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findBookingsForUserWithSchedule(
            @Param("userId") Long userId
    );

    boolean existsByBookingCodeIgnoreCase(
            String bookingCode
    );

    boolean existsByBookingCode(
            String bookingCode
    );

    Page<Booking> findByUserIdOrderByCreatedAtDesc(
            Long userId,
            Pageable pageable
    );

    @Query("""
        SELECT DISTINCT b
        FROM Booking b
        JOIN FETCH b.schedule s
        JOIN FETCH s.route r
        JOIN FETCH r.sourceCity
        JOIN FETCH r.destinationCity
        WHERE b.user.id = :userId
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findBookingsForDashboard(
            @Param("userId") Long userId,
            Pageable pageable
    );

    long countByUserIdAndStatus(
            Long userId,
            BookingStatus status
    );

    List<Booking> findByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId,
            BookingStatus status
    );

    Page<Booking> findByStatus(
            BookingStatus status,
            Pageable pageable
    );

    Page<Booking> findByScheduleId(
            Long scheduleId,
            Pageable pageable
    );

    // =========================================================
    // BOOKING DETAILS
    // =========================================================

    @Query("""
        SELECT b
        FROM Booking b
        JOIN FETCH b.user u
        JOIN FETCH b.schedule s
        JOIN FETCH s.bus bus
        JOIN FETCH s.route r
        JOIN FETCH r.sourceCity source
        JOIN FETCH r.destinationCity destination
        WHERE b.id = :bookingId
        """)
    Optional<Booking> findBookingDetails(
            @Param("bookingId") Long bookingId
    );

    // =========================================================
    // ADMIN BOOKING SEARCH
    // =========================================================

    @Query("""
        SELECT b
        FROM Booking b
        JOIN b.user u
        WHERE LOWER(b.bookingCode)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(u.email)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(u.phone)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(u.firstName)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(u.lastName)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    Page<Booking> searchBookings(
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // =========================================================
    // ADMIN ANALYTICS
    // =========================================================

    @Query("""
        SELECT b
        FROM Booking b
        WHERE b.createdAt >= :from
          AND b.createdAt < :to
        ORDER BY b.createdAt DESC
        """)
    Page<Booking> findBookingsBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );

    /*
     * Revenue is calculated only from confirmed bookings.
     */
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
          AND b.createdAt >= :from
          AND b.createdAt < :to
        """)
    BigDecimal calculateRevenue(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
        SELECT COUNT(b)
        FROM Booking b
        WHERE b.status = :status
          AND b.createdAt >= :from
          AND b.createdAt < :to
        """)
    long countBookingsByStatusAndDateRange(
            @Param("status") BookingStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    long countByStatus(
            BookingStatus status
    );

    long countByUserId(
            Long userId
    );

    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.user.id = :userId
          AND b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
        """)
    BigDecimal calculateCustomerRevenue(
            @Param("userId") Long userId
    );

    /*
     * Popular routes.
     *
     * Returns:
     * [routeId, bookingCount, revenue]
     */
    @Query("""
        SELECT b.schedule.route.id,
               COUNT(b),
               COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
        GROUP BY b.schedule.route.id
        ORDER BY COUNT(b) DESC
        """)
    List<Object[]> findPopularRoutes();

    /*
     * Popular buses.
     *
     * Returns:
     * [busId, bookingCount, revenue]
     */
    @Query("""
        SELECT b.schedule.bus.id,
               COUNT(b),
               COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
        GROUP BY b.schedule.bus.id
        ORDER BY COUNT(b) DESC
        """)
    List<Object[]> findBusBookingStatistics();

    /*
     * Daily confirmed booking revenue.
     *
     * Returns:
     * [date, bookingCount, revenue]
     */
    @Query("""
        SELECT FUNCTION('DATE', b.createdAt),
               COUNT(b),
               COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
          AND b.createdAt >= :from
          AND b.createdAt < :to
        GROUP BY FUNCTION('DATE', b.createdAt)
        ORDER BY FUNCTION('DATE', b.createdAt)
        """)
    List<Object[]> findDailyRevenue(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /*
     * Monthly confirmed booking revenue.
     *
     * Returns:
     * [month, year, bookingCount, revenue]
     */
    @Query("""
        SELECT FUNCTION('MONTH', b.createdAt),
               FUNCTION('YEAR', b.createdAt),
               COUNT(b),
               COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
          AND b.createdAt >= :from
          AND b.createdAt < :to
        GROUP BY
            FUNCTION('YEAR', b.createdAt),
            FUNCTION('MONTH', b.createdAt)
        ORDER BY
            FUNCTION('YEAR', b.createdAt),
            FUNCTION('MONTH', b.createdAt)
        """)
    List<Object[]> findMonthlyRevenue(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /*
     * Route bookings for a particular departure date.
     */
    @Query("""
        SELECT b.schedule.route.id,
               COUNT(b)
        FROM Booking b
        WHERE b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
          AND b.schedule.departureDate = :departureDate
        GROUP BY b.schedule.route.id
        ORDER BY COUNT(b) DESC
        """)
    List<Object[]> findRouteBookingCountsForDate(
            @Param("departureDate") LocalDate departureDate
    );
}