package com.tripnest.repository;

import com.tripnest.entity.Bus;
import com.tripnest.enums.BusStatus;
import com.tripnest.enums.BusType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BusRepository
        extends JpaRepository<Bus, Long>,
                JpaSpecificationExecutor<Bus> {

    Optional<Bus> findByBusNumberIgnoreCase(String busNumber);

    boolean existsByBusNumberIgnoreCase(String busNumber);

    List<Bus> findByStatus(BusStatus status);

    Page<Bus> findByStatus(
            BusStatus status,
            Pageable pageable
    );

    Page<Bus> findByBusType(
            BusType busType,
            Pageable pageable
    );

    Page<Bus> findByOperatorNameContainingIgnoreCase(
            String operatorName,
            Pageable pageable
    );

    Page<Bus> findByBusNameContainingIgnoreCase(
            String busName,
            Pageable pageable
    );

    long countByStatus(BusStatus status);

    long countByBusType(BusType busType);
}