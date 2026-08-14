package com.tripnest.dto.booking;

import jakarta.validation.constraints.Size;

public class BookingCancelRequest {

    @Size(
            max = 500,
            message = "Cancellation reason cannot exceed 500 characters"
    )
    private String reason;

    public BookingCancelRequest() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}