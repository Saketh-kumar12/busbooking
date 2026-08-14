package com.tripnest.payment;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Payment;
import com.tripnest.enums.PaymentMethod;
import com.tripnest.enums.PaymentStatus;
import com.tripnest.exception.BusinessException;
import com.tripnest.repository.PaymentRepository;
import com.tripnest.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MockPaymentGateway implements PaymentGateway {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    public MockPaymentGateway(
            PaymentRepository paymentRepository,
            PaymentService paymentService) {

        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
    }

    @Override
    @Transactional
    public Payment createPayment(
            Booking booking,
            PaymentMethod method) {

        if (booking == null) {
            throw new BusinessException("Booking is required.");
        }

        if (method == null) {
            throw new BusinessException("Payment method is required.");
        }

        Payment payment =
                paymentRepository
                        .findByBookingId(booking.getId())
                        .orElse(null);

        if (payment != null) {

            if (payment.getPaymentStatus()
                    == PaymentStatus.SUCCESS) {

                throw new BusinessException(
                        "This booking has already been paid."
                );
            }

            if (payment.getPaymentStatus()
                    == PaymentStatus.FAILED) {

                payment.setPaymentStatus(
                        PaymentStatus.PENDING
                );

                payment.setFailureReason(null);
                payment.setTransactionId(null);
                payment.setGatewayOrderId(null);
                payment.setGatewayMethod(null);
                payment.setPaidAt(null);
            }

            payment.setPaymentMethod(method);

            return paymentRepository.save(payment);
        }

        return paymentService.createPayment(
                booking.getId(),
                method
        );
    }

    @Override
    @Transactional
    public Payment simulateSuccess(Payment payment) {

        if (payment == null) {
            throw new BusinessException(
                    "Payment not found."
            );
        }

        if (payment.getPaymentStatus()
                == PaymentStatus.SUCCESS) {

            return payment;
        }

        if (payment.getPaymentStatus()
                != PaymentStatus.PENDING) {

            throw new BusinessException(
                    "Payment cannot be completed. Current status: "
                            + payment.getPaymentStatus()
            );
        }

        String transactionId =
                "MOCK-TXN-" +
                System.currentTimeMillis();

        /*
         * PaymentService owns the complete
         * payment-success workflow.
         *
         * It will:
         * PENDING
         *   -> SUCCESS
         *   -> confirm booking
         *   -> BOOK seats
         *   -> generate ticket
         */
        return paymentService.markPaymentSuccess(
                payment.getId(),
                transactionId
        );
    }

    @Override
    @Transactional
    public Payment simulateFailure(
            Payment payment,
            String reason) {

        if (payment == null) {
            throw new BusinessException(
                    "Payment not found."
            );
        }

        return paymentService.markPaymentFailed(
                payment.getId(),
                reason == null || reason.isBlank()
                        ? "Simulated payment failure"
                        : reason
        );
    }
}