package com.tripnest.repository;

import com.tripnest.entity.Passenger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PassengerRepository
        extends JpaRepository<Passenger, Long>,
                JpaSpecificationExecutor<Passenger> {

    List<Passenger> findByBookingId(Long bookingId);

    Page<Passenger> findByBookingId(
            Long bookingId,
            Pageable pageable
    );

    Page<Passenger> findByFullNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    @Query("""
        SELECT p
        FROM Passenger p
        JOIN FETCH p.booking b
        JOIN FETCH p.bookingSeat bs
        JOIN FETCH bs.seat s
        WHERE p.booking.id = :bookingId
        ORDER BY s.rowNumber ASC, s.columnNumber ASC
        """)
    List<Passenger> findPassengersWithSeats(
            @Param("bookingId") Long bookingId
    );

    long countByBookingId(Long bookingId);
}