package com.tripnest.repository;

import com.tripnest.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

public interface OfferRepository
        extends JpaRepository<Offer, Long> {

    Optional<Offer> findByCodeIgnoreCase(String code);

    List<Offer> findAllByOrderByCreatedAtDesc();

    @Query("""
        SELECT o
        FROM Offer o
        WHERE UPPER(o.code) = UPPER(:code)
          AND o.active = true
          AND o.validFrom <= :now
          AND o.validTo >= :now
          AND (
                o.minimumAmount IS NULL
                OR o.minimumAmount <= :bookingAmount
              )
    """)
    Optional<Offer> findApplicableOffer(
            @Param("code") String code,
            @Param("now") LocalDateTime now,
            @Param("bookingAmount")
            BigDecimal bookingAmount
    );
}