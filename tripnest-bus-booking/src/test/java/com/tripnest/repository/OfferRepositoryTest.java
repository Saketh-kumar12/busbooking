package com.tripnest.repository;

import com.tripnest.entity.Offer;

import com.tripnest.enums.DiscountType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class OfferRepositoryTest {

    @Autowired
    private OfferRepository repository;

    @Test
    void savesAndFindsOfferByCodeIgnoreCase() {
        Offer offer = new Offer();
        offer.setCode("TEST100");
        offer.setTitle("Test Offer");
        offer.setDiscountType(DiscountType.FIXED);
        offer.setDiscountValue(new BigDecimal("100.00"));
        offer.setMinimumAmount(new BigDecimal("500.00"));
        offer.setValidFrom(LocalDateTime.now().minusHours(1));
        offer.setValidTo(LocalDateTime.now().plusDays(1));
        offer.setUsageLimit(10);
        offer.setUsageCount(0);
        offer.setActive(true);

        repository.saveAndFlush(offer);

        assertTrue(repository.findByCodeIgnoreCase("test100").isPresent());
    }
}
