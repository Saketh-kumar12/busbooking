package com.tripnest.repository;

import com.tripnest.entity.Schedule;
import com.tripnest.enums.ScheduleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository
        extends JpaRepository<Schedule, Long>,
                JpaSpecificationExecutor<Schedule> {

    List<Schedule> findByDepartureDateAndStatus(
            LocalDate departureDate,
            ScheduleStatus status
    );

    Page<Schedule> findByDepartureDate(
            LocalDate departureDate,
            Pageable pageable
    );
    
  

    @Query("""
            SELECT DISTINCT s
            FROM Schedule s
            JOIN FETCH s.bus
            JOIN FETCH s.route r
            JOIN FETCH r.sourceCity
            JOIN FETCH r.destinationCity
            ORDER BY s.departureDate ASC, s.departureTime ASC
            """)
        List<Schedule> findAllWithDetails();
    

    Page<Schedule> findByStatus(
            ScheduleStatus status,
            Pageable pageable
    );

    List<Schedule> findByBusIdAndDepartureDate(
            Long busId,
            LocalDate departureDate
    );

    List<Schedule> findByRouteIdAndDepartureDateAndStatus(
            Long routeId,
            LocalDate departureDate,
            ScheduleStatus status
    );

    @Query("""
    	    SELECT s
    	    FROM Schedule s
    	    JOIN FETCH s.bus b
    	    JOIN FETCH s.route r
    	    JOIN FETCH r.sourceCity source
    	    JOIN FETCH r.destinationCity destination
    	    WHERE s.id = :scheduleId
    	    """)
    	Optional<Schedule> findByIdWithDetails(
    	        @Param("scheduleId") Long scheduleId
    	);
  
    @Query("""
        SELECT s
        FROM Schedule s
        JOIN FETCH s.bus b
        JOIN FETCH s.route r
        JOIN FETCH r.sourceCity source
        JOIN FETCH r.destinationCity destination
        WHERE source.id = :sourceCityId
          AND destination.id = :destinationCityId
          AND s.departureDate = :departureDate
          AND s.status = :status
        ORDER BY s.departureTime ASC
        """)
    List<Schedule> searchSchedules(
            @Param("sourceCityId") Long sourceCityId,
            @Param("destinationCityId") Long destinationCityId,
            @Param("departureDate") LocalDate departureDate,
            @Param("status") ScheduleStatus status
    );

    @Query("""
        SELECT s
        FROM Schedule s
        JOIN FETCH s.bus b
        JOIN FETCH s.route r
        JOIN FETCH r.sourceCity source
        JOIN FETCH r.destinationCity destination
        WHERE source.id = :sourceCityId
          AND destination.id = :destinationCityId
          AND s.departureDate = :departureDate
          AND s.status = :status
        ORDER BY s.departureTime ASC
        """)
    Page<Schedule> searchSchedulesPage(
            @Param("sourceCityId") Long sourceCityId,
            @Param("destinationCityId") Long destinationCityId,
            @Param("departureDate") LocalDate departureDate,
            @Param("status") ScheduleStatus status,
            Pageable pageable
    );

    @Query("""
        SELECT s
        FROM Schedule s
        WHERE s.bus.id = :busId
          AND s.departureDate = :departureDate
          AND s.status NOT IN :excludedStatuses
          AND (
                s.departureTime < :arrivalTime
                AND s.arrivalTime > :departureTime
              )
        """)
    List<Schedule> findPotentialConflictingSchedules(
            @Param("busId") Long busId,
            @Param("departureDate") LocalDate departureDate,
            @Param("departureTime") LocalTime departureTime,
            @Param("arrivalTime") LocalTime arrivalTime,
            @Param("excludedStatuses") List<ScheduleStatus> excludedStatuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM Schedule s
        WHERE s.id = :scheduleId
        """)
    Optional<Schedule> findByIdForUpdate(
            @Param("scheduleId") Long scheduleId
    );

    long countByStatus(ScheduleStatus status);

    long countByDepartureDate(LocalDate departureDate);
}