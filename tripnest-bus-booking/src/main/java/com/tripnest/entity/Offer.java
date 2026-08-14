package com.tripnest.entity;

import com.tripnest.enums.DiscountType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(
        name = "offers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_offers_code",
                        columnNames = "code"
                )
        },
        indexes = {
                @Index(
                        name = "idx_offers_active",
                        columnList = "active"
                ),
                @Index(
                        name = "idx_offers_validity",
                        columnList = "valid_from, valid_to"
                )
        }
)
public class Offer extends BaseEntity {

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    private DiscountType discountType;

    @Column(
            name = "discount_value",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal discountValue;

    @Column(
            name = "minimum_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal minimumAmount;

    @Column(
            name = "maximum_discount",
            precision = 12,
            scale = 2
    )
    private BigDecimal maximumDiscount;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_to", nullable = false)
    private LocalDateTime validTo;

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "usage_count", nullable = false)
    private Integer usageCount = 0;

    @Column(name = "active", nullable = false)
    private boolean active = true;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public DiscountType getDiscountType() {
		return discountType;
	}

	public void setDiscountType(DiscountType discountType) {
		this.discountType = discountType;
	}

	public BigDecimal getDiscountValue() {
		return discountValue;
	}

	public void setDiscountValue(BigDecimal discountValue) {
		this.discountValue = discountValue;
	}

	public BigDecimal getMinimumAmount() {
		return minimumAmount;
	}

	public void setMinimumAmount(BigDecimal minimumAmount) {
		this.minimumAmount = minimumAmount;
	}

	public BigDecimal getMaximumDiscount() {
		return maximumDiscount;
	}

	public void setMaximumDiscount(BigDecimal maximumDiscount) {
		this.maximumDiscount = maximumDiscount;
	}

	public LocalDateTime getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(LocalDateTime validFrom) {
		this.validFrom = validFrom;
	}

	public LocalDateTime getValidTo() {
		return validTo;
	}

	public void setValidTo(LocalDateTime validTo) {
		this.validTo = validTo;
	}

	public Integer getUsageLimit() {
		return usageLimit;
	}

	public void setUsageLimit(Integer usageLimit) {
		this.usageLimit = usageLimit;
	}

	public Integer getUsageCount() {
		return usageCount;
	}

	public void setUsageCount(Integer usageCount) {
		this.usageCount = usageCount;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Offer(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, String code, String title,
			String description, DiscountType discountType, BigDecimal discountValue, BigDecimal minimumAmount,
			BigDecimal maximumDiscount, LocalDateTime validFrom, LocalDateTime validTo, Integer usageLimit,
			Integer usageCount, boolean active) {
		super(id, createdAt, updatedAt, version);
		this.code = code;
		this.title = title;
		this.description = description;
		this.discountType = discountType;
		this.discountValue = discountValue;
		this.minimumAmount = minimumAmount;
		this.maximumDiscount = maximumDiscount;
		this.validFrom = validFrom;
		this.validTo = validTo;
		this.usageLimit = usageLimit;
		this.usageCount = usageCount;
		this.active = active;
	}

	public Offer() {
		super();
	}

	public Offer(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version) {
		super(id, createdAt, updatedAt, version);
	}



}