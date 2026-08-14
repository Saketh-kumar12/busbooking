package com.tripnest.payment;

import com.tripnest.entity.Booking;
import com.tripnest.entity.Payment;
import com.tripnest.enums.PaymentMethod;

public interface PaymentGateway {
    Payment createPayment(Booking booking, PaymentMethod method);
    Payment simulateSuccess(Payment payment);
    Payment simulateFailure(Payment payment, String reason);
}
