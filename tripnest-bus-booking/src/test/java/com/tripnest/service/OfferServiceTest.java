package com.tripnest.service;

import com.tripnest.entity.Offer;
import com.tripnest.enums.DiscountType;
import com.tripnest.repository.OfferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository repository;

    @Test
    void validatesActiveOffer() {
        Offer offer = offer("WELCOME100", DiscountType.FIXED, "100", 0, 1000);
        when(repository.findApplicableOffer(eq("WELCOME100"), any(LocalDateTime.class), eq(new BigDecimal("899.00"))))
                .thenReturn(Optional.of(offer));

        Offer result = new OfferService(repository).validateOffer(" welcome100 ", new BigDecimal("899.00"));

        assertEquals("WELCOME100", result.getCode());
        verify(repository).findApplicableOffer(eq("WELCOME100"), any(LocalDateTime.class), eq(new BigDecimal("899.00")));
    }

    @Test
    void rejectsOfferAtUsageLimit() {
        Offer offer = offer("LIMITED", DiscountType.FIXED, "50", 10, 10);
        when(repository.findApplicableOffer(eq("LIMITED"), any(LocalDateTime.class), eq(new BigDecimal("500.00"))))
                .thenReturn(Optional.of(offer));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new OfferService(repository).validateOffer("LIMITED", new BigDecimal("500.00")));

        assertTrue(ex.getMessage().toLowerCase().contains("usage"));
    }

    @Test
    void rejectsInactiveOffer() {
        Offer offer = offer("OFF", DiscountType.FIXED, "50", 0, 100);
        offer.setActive(false);
        when(repository.findApplicableOffer(eq("OFF"), any(LocalDateTime.class), eq(new BigDecimal("500.00"))))
                .thenReturn(Optional.of(offer));

        assertThrows(IllegalArgumentException.class,
                () -> new OfferService(repository).validateOffer("OFF", new BigDecimal("500.00")));
    }

    private Offer offer(String code, DiscountType type, String value, int usage, int limit) {
        Offer offer = new Offer();
        offer.setCode(code);
        offer.setTitle(code);
        offer.setDiscountType(type);
        offer.setDiscountValue(new BigDecimal(value));
        offer.setMinimumAmount(new BigDecimal("100"));
        offer.setMaximumDiscount(new BigDecimal("200"));
        offer.setValidFrom(LocalDateTime.now().minusDays(1));
        offer.setValidTo(LocalDateTime.now().plusDays(1));
        offer.setUsageCount(usage);
        offer.setUsageLimit(limit);
        offer.setActive(true);
        return offer;
    }
}
