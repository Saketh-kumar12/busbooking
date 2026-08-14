package com.tripnest.repository;

import com.tripnest.entity.Payment;
import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long>,
                JpaSpecificationExecutor<Payment> {

    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByTransactionId(
            String transactionId
    );
    @Query("""
    	    SELECT p
    	    FROM Payment p
    	    JOIN FETCH p.booking b
    	    JOIN FETCH b.user u
    	    WHERE p.id = :paymentId
    	    """)
    	Optional<Payment> findByIdWithBookingAndUser(
    	        @Param("paymentId") Long paymentId
    	);

    Optional<Payment> findByPaymentId(
            String paymentId
    );

    Optional<Payment> findByGatewayOrderId(
            String gatewayOrderId
    );

    boolean existsByTransactionId(
            String transactionId
    );

    boolean existsByPaymentId(
            String paymentId
    );

    Page<Payment> findByPaymentStatus(
            PaymentStatus status,
            Pageable pageable
    );

    Page<Payment> findByPaymentMethod(
            PaymentMethod method,
            Pageable pageable
    );

    @Query("""
        SELECT p
        FROM Payment p
        JOIN FETCH p.booking b
        JOIN FETCH b.user u
        WHERE p.createdAt >= :from
          AND p.createdAt < :to
        ORDER BY p.createdAt DESC
        """)
    Page<Payment> findPaymentsBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.paymentStatus = com.tripnest.enums.PaymentStatus.SUCCESS
          AND p.paidAt >= :from
          AND p.paidAt < :to
        """)
    BigDecimal calculateSuccessfulPayments(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
    	    SELECT COALESCE(SUM(p.refundAmount), 0)
    	    FROM Payment p
    	    WHERE p.paymentStatus IN (
    	        com.tripnest.enums.PaymentStatus.REFUNDED,
    	        com.tripnest.enums.PaymentStatus.PARTIALLY_REFUNDED
    	    )
    	    AND p.refundedAt >= :from
    	    AND p.refundedAt < :to
    	""")
    	BigDecimal calculateRefunds(
    	        @Param("from") LocalDateTime from,
    	        @Param("to") LocalDateTime to
    	);

    long countByPaymentStatus(
            PaymentStatus status
    );

    long countByPaymentMethod(
            PaymentMethod method
    );
}