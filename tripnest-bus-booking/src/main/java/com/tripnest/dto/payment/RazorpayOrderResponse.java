package com.tripnest.dto.payment;

import java.math.BigDecimal;

public class RazorpayOrderResponse {
    private Long paymentId;
    private String internalPaymentId;
    private String orderId;
    private Long amountSubunits;
    private BigDecimal amount;
    private String currency;
    private String keyId;
    private String bookingCode;

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public String getInternalPaymentId() { return internalPaymentId; }
    public void setInternalPaymentId(String internalPaymentId) { this.internalPaymentId = internalPaymentId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public Long getAmountSubunits() { return amountSubunits; }
    public void setAmountSubunits(Long amountSubunits) { this.amountSubunits = amountSubunits; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
}
