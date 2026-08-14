package com.tripnest.dto.analytics;

import java.math.BigDecimal;

public record TrendPoint(String label, long bookings, BigDecimal revenue) {}
