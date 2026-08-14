package com.tripnest.payment;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Payment;
import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.PaymentStatus;
import com.tripnest.repository.PaymentRepository;
import com.tripnest.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MockPaymentGatewayTest {

    @Mock PaymentRepository paymentRepository;
    @Mock PaymentService paymentService;

    @Test
    void createsNewPaymentThroughPaymentService() {
        Booking booking = new Booking();
        booking.setId(42L);
        Payment created = new Payment();
        created.setPaymentId("PAY-1");
        created.setAmount(new BigDecimal("899.00"));
        when(paymentRepository.findByBookingId(42L)).thenReturn(Optional.empty());
        when(paymentService.createPayment(42L, PaymentMethod.UPI)).thenReturn(created);

        Payment result = new MockPaymentGateway(paymentRepository, paymentService)
                .createPayment(booking, PaymentMethod.UPI);

        assertSame(created, result);
        verify(paymentService).createPayment(42L, PaymentMethod.UPI);
    }

    @Test
    void resetsFailedPaymentForRetry() {
        Booking booking = new Booking();
        booking.setId(7L);
        Payment payment = new Payment();
        payment.setPaymentStatus(PaymentStatus.FAILED);
        payment.setFailureReason("declined");
        payment.setTransactionId("old-txn");
        payment.setGatewayOrderId("old-order");
        payment.setGatewayMethod("old");
        when(paymentRepository.findByBookingId(7L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment result = new MockPaymentGateway(paymentRepository, paymentService)
                .createPayment(booking, PaymentMethod.CREDIT_CARD);

        assertSame(payment, result);
        assertEquals(PaymentStatus.PENDING, payment.getPaymentStatus());
        assertNull(payment.getFailureReason());
        assertNull(payment.getTransactionId());
        assertNull(payment.getGatewayOrderId());
        assertNull(payment.getGatewayMethod());
        assertEquals(PaymentMethod.CREDIT_CARD, payment.getPaymentMethod());
        verify(paymentRepository).save(payment);
    }
}
