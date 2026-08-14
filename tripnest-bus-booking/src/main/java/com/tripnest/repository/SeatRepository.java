package com.tripnest.repository;

import com.tripnest.entity.Seat;
import com.tripnest.enums.SeatPosition;
import com.tripnest.enums.SeatType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeatRepository
        extends JpaRepository<Seat, Long>,
                JpaSpecificationExecutor<Seat> {

    Optional<Seat> findByBusIdAndSeatNumber(
            Long busId,
            String seatNumber
    );

    boolean existsByBusIdAndSeatNumber(
            Long busId,
            String seatNumber
    );

    List<Seat> findByBusIdAndActiveTrueOrderByRowNumberAscColumnNumberAsc(
            Long busId
    );

    List<Seat> findByBusIdOrderByRowNumberAscColumnNumberAsc(
            Long busId
    );

    Page<Seat> findByBusId(
            Long busId,
            Pageable pageable
    );

    List<Seat> findByBusIdAndSeatType(
            Long busId,
            SeatType seatType
    );

    List<Seat> findByBusIdAndPosition(
            Long busId,
            SeatPosition position
    );

    long countByBusIdAndActiveTrue(Long busId);

    @Query("""
        SELECT s
        FROM Seat s
        WHERE s.bus.id = :busId
          AND s.active = true
          AND s.id NOT IN (
              SELECT bs.seat.id
              FROM BookingSeat bs
              WHERE bs.schedule.id = :scheduleId
                AND (
                    bs.status = com.tripnest.enums.SeatStatus.BOOKED
                    OR (
                        bs.status = com.tripnest.enums.SeatStatus.LOCKED
                        AND bs.lockedUntil > CURRENT_TIMESTAMP
                    )
                )
          )
        ORDER BY s.rowNumber ASC, s.columnNumber ASC
        """)
    List<Seat> findAvailableSeats(
            @Param("busId") Long busId,
            @Param("scheduleId") Long scheduleId
    );
}