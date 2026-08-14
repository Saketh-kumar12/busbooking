package com.tripnest.repository;

import com.tripnest.entity.City;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CityRepository
        extends JpaRepository<City, Long>,
                JpaSpecificationExecutor<City> {

    Optional<City> findByNameIgnoreCaseAndStateIgnoreCase(
            String name,
            String state
    );

    boolean existsByNameIgnoreCaseAndStateIgnoreCase(
            String name,
            String state
    );

    List<City> findByActiveTrueOrderByNameAsc();

    Page<City> findByActive(
            boolean active,
            Pageable pageable
    );

    Page<City> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );
}