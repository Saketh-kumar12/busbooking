package com.tripnest.service;

import com.tripnest.entity.Offer;
import com.tripnest.enums.DiscountType;
import com.tripnest.exception.ResourceNotFoundException;
import com.tripnest.repository.OfferRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class OfferService {

    private final OfferRepository offerRepository;


    public OfferService(
            OfferRepository offerRepository
    ) {

        this.offerRepository =
                offerRepository;
    }


    // =========================================================
    // VALIDATE OFFER
    // =========================================================

    @Transactional(readOnly = true)
    public Offer validateOffer(
            String code,
            BigDecimal bookingAmount
    ) {

        if (code == null ||
                code.isBlank()) {

            throw new IllegalArgumentException(
                    "Offer code is required."
            );
        }

        if (bookingAmount == null ||
                bookingAmount.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            throw new IllegalArgumentException(
                    "Booking amount must be greater than zero."
            );
        }

        String normalizedCode =
                code.trim().toUpperCase();

        Offer offer =
                offerRepository
                        .findApplicableOffer(
                                normalizedCode,
                                LocalDateTime.now(),
                                bookingAmount
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Invalid or expired offer."
                                )
                        );

        /*
         * Active validation.
         */
        if (!offer.isActive()) {

            throw new IllegalArgumentException(
                    "Offer is inactive."
            );
        }

        /*
         * Usage validation.
         */
        int usageCount =
                offer.getUsageCount() == null
                        ? 0
                        : offer.getUsageCount();

        if (offer.getUsageLimit() != null &&
                usageCount >=
                        offer.getUsageLimit()) {

            throw new IllegalArgumentException(
                    "Offer usage limit reached."
            );
        }

        /*
         * Minimum booking amount.
         */
        if (offer.getMinimumAmount() != null &&
                bookingAmount.compareTo(
                        offer.getMinimumAmount()
                ) < 0) {

            throw new IllegalArgumentException(
                    "Minimum booking amount is ₹"
                            + offer.getMinimumAmount()
            );
        }

        /*
         * Validity period.
         */
        LocalDateTime now =
                LocalDateTime.now();

        if (offer.getValidFrom() != null &&
                now.isBefore(
                        offer.getValidFrom()
                )) {

            throw new IllegalArgumentException(
                    "Offer is not active yet."
            );
        }

        if (offer.getValidTo() != null &&
                now.isAfter(
                        offer.getValidTo()
                )) {

            throw new IllegalArgumentException(
                    "Offer has expired."
            );
        }

        return offer;
    }


    // =========================================================
    // CALCULATE DISCOUNT
    // =========================================================

    public BigDecimal calculateDiscount(
            Offer offer,
            BigDecimal bookingAmount
    ) {

        if (offer == null) {
            return BigDecimal.ZERO;
        }

        if (bookingAmount == null ||
                bookingAmount.compareTo(
                        BigDecimal.ZERO
                ) <= 0) {

            return BigDecimal.ZERO;
        }

        BigDecimal discount;

        if (offer.getDiscountType()
                == DiscountType.PERCENTAGE) {

            discount =
                    bookingAmount
                            .multiply(
                                    offer.getDiscountValue()
                            )
                            .divide(
                                    BigDecimal.valueOf(100),
                                    2,
                                    RoundingMode.HALF_UP
                            );

        } else if (offer.getDiscountType()
                == DiscountType.FIXED ||
                offer.getDiscountType() == DiscountType.FLAT) {

            discount =
                    offer.getDiscountValue();

        } else {

            discount =
                    BigDecimal.ZERO;
        }

        /*
         * Maximum discount.
         */
        if (offer.getMaximumDiscount() != null) {

            discount =
                    discount.min(
                            offer.getMaximumDiscount()
                    );
        }

        /*
         * Discount cannot exceed booking amount.
         */
        discount =
                discount.min(
                        bookingAmount
                );

        return discount.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }


    // =========================================================
    // INCREMENT USAGE
    // =========================================================

    @Transactional
    public void incrementUsage(
            Long offerId
    ) {

        if (offerId == null) {

            throw new IllegalArgumentException(
                    "Offer ID cannot be null."
            );
        }

        Offer offer =
                offerRepository
                        .findById(
                                offerId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Offer not found."
                                )
                        );

        int usageCount =
                offer.getUsageCount() == null
                        ? 0
                        : offer.getUsageCount();

        if (offer.getUsageLimit() != null &&
                usageCount >=
                        offer.getUsageLimit()) {

            throw new ResourceNotFoundException(
                    "Offer usage limit reached."
            );
        }

        offer.setUsageCount(
                usageCount + 1
        );

        offerRepository.save(
                offer
        );
    }

    @Transactional
    public Offer createOffer(String code, String title, String description,
                             DiscountType discountType, BigDecimal discountValue,
                             BigDecimal minimumAmount, BigDecimal maximumDiscount,
                             LocalDateTime validFrom, LocalDateTime validTo,
                             Integer usageLimit) {
        validateDefinition(code, title, discountType, discountValue, minimumAmount,
                maximumDiscount, validFrom, validTo, usageLimit);
        String normalized = code.trim().toUpperCase();
        if (offerRepository.findByCodeIgnoreCase(normalized).isPresent()) {
            throw new IllegalArgumentException("Offer code already exists.");
        }
        Offer offer = new Offer();
        offer.setCode(normalized);
        offer.setTitle(title.trim());
        offer.setDescription(description == null ? null : description.trim());
        offer.setDiscountType(discountType);
        offer.setDiscountValue(discountValue.setScale(2, RoundingMode.HALF_UP));
        offer.setMinimumAmount(minimumAmount.setScale(2, RoundingMode.HALF_UP));
        offer.setMaximumDiscount(maximumDiscount == null ? null : maximumDiscount.setScale(2, RoundingMode.HALF_UP));
        offer.setValidFrom(validFrom);
        offer.setValidTo(validTo);
        offer.setUsageLimit(usageLimit);
        offer.setUsageCount(0);
        offer.setActive(true);
        return offerRepository.save(offer);
    }

    @Transactional
    public Offer updateOffer(Long id, String code, String title, String description,
                             DiscountType discountType, BigDecimal discountValue,
                             BigDecimal minimumAmount, BigDecimal maximumDiscount,
                             LocalDateTime validFrom, LocalDateTime validTo,
                             Integer usageLimit) {
        validateDefinition(code, title, discountType, discountValue, minimumAmount,
                maximumDiscount, validFrom, validTo, usageLimit);
        Offer offer = getById(id);
        String normalized = code.trim().toUpperCase();
        offerRepository.findByCodeIgnoreCase(normalized).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw new IllegalArgumentException("Offer code already exists.");
        });
        offer.setCode(normalized);
        offer.setTitle(title.trim());
        offer.setDescription(description == null ? null : description.trim());
        offer.setDiscountType(discountType);
        offer.setDiscountValue(discountValue.setScale(2, RoundingMode.HALF_UP));
        offer.setMinimumAmount(minimumAmount.setScale(2, RoundingMode.HALF_UP));
        offer.setMaximumDiscount(maximumDiscount == null ? null : maximumDiscount.setScale(2, RoundingMode.HALF_UP));
        offer.setValidFrom(validFrom);
        offer.setValidTo(validTo);
        offer.setUsageLimit(usageLimit);
        return offerRepository.save(offer);
    }

    @Transactional(readOnly = true)
    public Offer getById(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found."));
    }

    @Transactional(readOnly = true)
    public java.util.List<Offer> findAll() {
        return offerRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void changeStatus(Long id, boolean active) {
        Offer offer = getById(id);
        offer.setActive(active);
        offerRepository.save(offer);
    }

    private void validateDefinition(String code, String title, DiscountType type,
                                    BigDecimal value, BigDecimal minimum,
                                    BigDecimal maximum, LocalDateTime from,
                                    LocalDateTime to, Integer usageLimit) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Offer code is required.");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Offer title is required.");
        if (type == null) throw new IllegalArgumentException("Discount type is required.");
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Discount value must be greater than zero.");
        if (type == DiscountType.PERCENTAGE && value.compareTo(BigDecimal.valueOf(100)) > 0) throw new IllegalArgumentException("Percentage discount cannot exceed 100%.");
        if (minimum == null || minimum.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Minimum amount cannot be negative.");
        if (maximum != null && maximum.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Maximum discount cannot be negative.");
        if (from == null || to == null || !to.isAfter(from)) throw new IllegalArgumentException("Valid-to must be after valid-from.");
        if (usageLimit != null && usageLimit < 1) throw new IllegalArgumentException("Usage limit must be at least 1.");
    }

}