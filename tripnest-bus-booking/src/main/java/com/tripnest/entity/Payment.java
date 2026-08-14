package com.tripnest.entity;

import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(
        name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payments_booking",
                        columnNames = "booking_id"
                ),
                @UniqueConstraint(
                        name = "uk_payments_transaction_id",
                        columnNames = "transaction_id"
                ),
                @UniqueConstraint(
                        name = "uk_payments_payment_id",
                        columnNames = "payment_id"
                )
        },
        indexes = {
                @Index(
                        name = "idx_payments_status",
                        columnList = "payment_status"
                ),
                @Index(
                        name = "idx_payments_method",
                        columnList = "payment_method"
                ),
                @Index(
                        name = "idx_payments_created_at",
                        columnList = "created_at"
                )
        }
)
public class Payment extends BaseEntity {

	
	@Column(
	        name = "failure_reason",
	        length = 500
	)
	private String failureReason;
	
	
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "booking_id",
            nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(
                    name = "fk_payments_booking"
            )
    )
    private Booking booking;

    @Column(
            name = "transaction_id",
            length = 100
    )
    private String transactionId;

    @Column(
            name = "gateway_order_id",
            length = 100,
            unique = true
    )
    private String gatewayOrderId;

    @Column(
            name = "gateway_method",
            length = 40
    )
    private String gatewayMethod;

    @Column(
            name = "payment_id",
            nullable = false,
            unique = true,
            length = 50
    )
    private String paymentId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "refund_amount", precision = 12, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

	

	public String getFailureReason() {
		return failureReason;
	}

	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}

	public Payment() {
		
	}

	public Payment(Long id, LocalDateTime createdAt, LocalDateTime updatedAt, Long version, String failureReason,
			Booking booking, String transactionId, String paymentId, BigDecimal amount, PaymentMethod paymentMethod,
			PaymentStatus paymentStatus, LocalDateTime paidAt, BigDecimal refundAmount, LocalDateTime refundedAt) {
		super(id, createdAt, updatedAt, version);
		this.failureReason = failureReason;
		this.booking = booking;
		this.transactionId = transactionId;
		this.paymentId = paymentId;
		this.amount = amount;
		this.paymentMethod = paymentMethod;
		this.paymentStatus = paymentStatus;
		this.paidAt = paidAt;
		this.refundAmount = refundAmount;
		this.refundedAt = refundedAt;
	}

	public Booking getBooking() {
		return booking;
	}

	public void setBooking(Booking booking) {
		this.booking = booking;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getGatewayOrderId() {
		return gatewayOrderId;
	}

	public void setGatewayOrderId(String gatewayOrderId) {
		this.gatewayOrderId = gatewayOrderId;
	}

	public String getGatewayMethod() {
		return gatewayMethod;
	}

	public void setGatewayMethod(String gatewayMethod) {
		this.gatewayMethod = gatewayMethod;
	}

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(PaymentMethod paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public PaymentStatus getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(PaymentStatus paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public LocalDateTime getPaidAt() {
		return paidAt;
	}

	public void setPaidAt(LocalDateTime paidAt) {
		this.paidAt = paidAt;
	}

	public BigDecimal getRefundAmount() {
		return refundAmount;
	}

	public void setRefundAmount(BigDecimal refundAmount) {
		this.refundAmount = refundAmount;
	}

	public LocalDateTime getRefundedAt() {
		return refundedAt;
	}

	public void setRefundedAt(LocalDateTime refundedAt) {
		this.refundedAt = refundedAt;
	}



}