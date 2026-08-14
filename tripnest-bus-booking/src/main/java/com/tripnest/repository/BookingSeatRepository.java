package com.tripnest.repository;

import com.tripnest.entity.BookingSeat;
import com.tripnest.enums.SeatStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingSeatRepository
        extends JpaRepository<BookingSeat, Long>,
                JpaSpecificationExecutor<BookingSeat> {
	@Query("""
		    SELECT COALESCE(SUM(s.bus.totalSeats), 0)
		    FROM Schedule s
		    WHERE s.bus.id = :busId
		      AND s.status <> com.tripnest.enums.ScheduleStatus.CANCELLED
		    """)
		long countTotalCapacityForBus(
		        @Param("busId") Long busId
		);

    // =========================================================
    // BASIC QUERIES
    // =========================================================

    List<BookingSeat> findByScheduleId(
            Long scheduleId
    );

    List<BookingSeat> findByScheduleIdAndStatus(
            Long scheduleId,
            SeatStatus status
    );

    Optional<BookingSeat> findByIdAndBookingId(
            Long id,
            Long bookingId
    );

    List<BookingSeat> findByBookingId(
            Long bookingId
    );

    Optional<BookingSeat> findByScheduleIdAndSeatId(
            Long scheduleId,
            Long seatId
    );

    boolean existsByScheduleIdAndSeatIdAndStatus(
            Long scheduleId,
            Long seatId,
            SeatStatus status
    );

    long countByScheduleIdAndStatus(
            Long scheduleId,
            SeatStatus status
    );

    long countByStatus(
            SeatStatus status
    );

    // =========================================================
    // SEAT DETAILS
    // =========================================================

    @Query("""
        SELECT bs.seat.id
        FROM BookingSeat bs
        WHERE bs.schedule.id = :scheduleId
          AND bs.status =
              com.tripnest.enums.SeatStatus.BOOKED
        """)
    List<Long> findBookedSeatIdsByScheduleId(
            @Param("scheduleId") Long scheduleId
    );

    @Query("""
        SELECT bs
        FROM BookingSeat bs
        JOIN FETCH bs.seat s
        WHERE bs.booking.id = :bookingId
        ORDER BY s.seatNumber
        """)
    List<BookingSeat> findByBookingIdWithSeat(
            @Param("bookingId") Long bookingId
    );

    // =========================================================
    // SEAT AVAILABILITY / LOCKING
    // =========================================================

    @Query("""
        SELECT bs
        FROM BookingSeat bs
        WHERE bs.schedule.id = :scheduleId
          AND bs.seat.id IN :seatIds
          AND (
                bs.status =
                    com.tripnest.enums.SeatStatus.BOOKED
                OR (
                    bs.status =
                        com.tripnest.enums.SeatStatus.LOCKED
                    AND bs.lockedUntil > :currentTime
                )
              )
        """)
    List<BookingSeat> findUnavailableSeats(
            @Param("scheduleId") Long scheduleId,
            @Param("seatIds") Collection<Long> seatIds,
            @Param("currentTime") LocalDateTime currentTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT bs
        FROM BookingSeat bs
        WHERE bs.schedule.id = :scheduleId
          AND bs.seat.id IN :seatIds
        """)
    List<BookingSeat> findSeatsForUpdate(
            @Param("scheduleId") Long scheduleId,
            @Param("seatIds") Collection<Long> seatIds
    );

    @Query("""
        SELECT CASE
            WHEN COUNT(bs) = 0
            THEN true
            ELSE false
        END
        FROM BookingSeat bs
        WHERE bs.booking.id = :bookingId
          AND bs.status <>
              com.tripnest.enums.SeatStatus.AVAILABLE
        """)
    boolean areAllSeatsReleased(
            @Param("bookingId") Long bookingId
    );

    @Query("""
        SELECT bs
        FROM BookingSeat bs
        WHERE bs.status =
              com.tripnest.enums.SeatStatus.LOCKED
          AND bs.lockedUntil IS NOT NULL
          AND bs.lockedUntil < :now
        """)
    List<BookingSeat> findExpiredLocks(
            @Param("now") LocalDateTime now
    );

    @Query("""
        SELECT CASE
            WHEN COUNT(bs) > 0
            THEN true
            ELSE false
        END
        FROM BookingSeat bs
        JOIN bs.booking b
        WHERE b.user.id = :userId
          AND b.schedule.id = :scheduleId
          AND bs.seat.id IN :seatIds
          AND b.status IN (
              com.tripnest.enums.BookingStatus.PENDING,
              com.tripnest.enums.BookingStatus.CONFIRMED
          )
        """)
    boolean existsActiveBookingForUserAndSeats(
            @Param("userId") Long userId,
            @Param("scheduleId") Long scheduleId,
            @Param("seatIds") Collection<Long> seatIds
    );

    // =========================================================
    // ADMIN ANALYTICS
    // =========================================================

    /*
     * Number of booked seats whose booking was created
     * inside the requested date/time range.
     */
    @Query("""
        SELECT COUNT(bs)
        FROM BookingSeat bs
        JOIN bs.booking b
        WHERE bs.status =
              com.tripnest.enums.SeatStatus.BOOKED
          AND b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
          AND b.createdAt >= :from
          AND b.createdAt < :to
        """)
    long countBookedSeatsBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    /*
     * Total seat capacity of schedules departing during
     * the requested date range.
     *
     * Upper date boundary is exclusive.
     */
    @Query("""
        SELECT COALESCE(SUM(s.bus.totalSeats), 0)
        FROM Schedule s
        WHERE s.departureDate >= :fromDate
          AND s.departureDate < :toDate
          AND s.status <>
              com.tripnest.enums.ScheduleStatus.CANCELLED
        """)
    long countCapacityBetweenDates(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    /*
     * Capacity of schedules operated by one bus.
     */
    @Query("""
        SELECT COALESCE(SUM(s.bus.totalSeats), 0)
        FROM Schedule s
        WHERE s.departureDate >= :fromDate
          AND s.departureDate < :toDate
          AND s.bus.id = :busId
          AND s.status <>
              com.tripnest.enums.ScheduleStatus.CANCELLED
        """)
    long countCapacityForBusBetweenDates(
            @Param("busId") Long busId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    /*
     * Count confirmed booked seats for a bus.
     */
    @Query("""
        SELECT COUNT(bs)
        FROM BookingSeat bs
        JOIN bs.booking b
        JOIN bs.seat seat
        WHERE bs.status =
              com.tripnest.enums.SeatStatus.BOOKED
          AND b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
          AND seat.bus.id = :busId
        """)
    long countBookedSeatsForBus(
            @Param("busId") Long busId
    );

    /*
     * Kept for compatibility with existing service code.
     *
     * Counts the total capacity of schedules that have
     * confirmed bookings without multiplying capacity by
     * the number of bookings.
     */
    @Query("""
        SELECT COALESCE(
            SUM(DISTINCT b.schedule.id * 0 + b.schedule.bus.totalSeats),
            0
        )
        FROM Booking b
        WHERE b.schedule.bus.id = :busId
          AND b.status =
              com.tripnest.enums.BookingStatus.CONFIRMED
        """)
    long countCapacityForBus(
            @Param("busId") Long busId
    );
}