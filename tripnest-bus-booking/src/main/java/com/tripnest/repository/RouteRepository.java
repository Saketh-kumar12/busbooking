package com.tripnest.repository;

import com.tripnest.entity.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RouteRepository
        extends JpaRepository<Route, Long>,
                JpaSpecificationExecutor<Route> {

    /*
     * Find one route together with both cities.
     * This prevents LazyInitializationException when
     * sourceCity/destinationCity are accessed outside the
     * repository query.
     */
    @Query("""
        SELECT r
        FROM Route r
        JOIN FETCH r.sourceCity
        JOIN FETCH r.destinationCity
        WHERE r.id = :id
        """)
    Optional<Route> findByIdWithCities(
            @Param("id") Long id
    );

    /*
     * Find active route between two cities.
     */
    @Query("""
        SELECT r
        FROM Route r
        JOIN FETCH r.sourceCity
        JOIN FETCH r.destinationCity
        WHERE r.sourceCity.id = :sourceCityId
          AND r.destinationCity.id = :destinationCityId
          AND r.active = true
        """)
    Optional<Route> findActiveRoute(
            @Param("sourceCityId") Long sourceCityId,
            @Param("destinationCityId") Long destinationCityId
    );

    /*
     * Admin route listing.
     */
    @Query("""
        SELECT r
        FROM Route r
        JOIN FETCH r.sourceCity
        JOIN FETCH r.destinationCity
        ORDER BY r.sourceCity.name ASC,
                 r.destinationCity.name ASC
        """)
    List<Route> findAllWithCities();

    /*
     * Active routes with city information.
     */
    @Query("""
        SELECT r
        FROM Route r
        JOIN FETCH r.sourceCity
        JOIN FETCH r.destinationCity
        WHERE r.active = true
        ORDER BY r.sourceCity.name ASC,
                 r.destinationCity.name ASC
        """)
    List<Route> findActiveWithCities();

    boolean existsBySourceCityIdAndDestinationCityId(
            Long sourceCityId,
            Long destinationCityId
    );

    List<Route> findByActiveTrueOrderBySourceCityNameAscDestinationCityNameAsc();

    Page<Route> findByActive(
            boolean active,
            Pageable pageable
    );

    /*
     * Search routes by source or destination city.
     */
    @Query("""
        SELECT r
        FROM Route r
        JOIN FETCH r.sourceCity source
        JOIN FETCH r.destinationCity destination
        WHERE LOWER(source.name)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(destination.name)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
        """)
    Page<Route> searchByCity(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}