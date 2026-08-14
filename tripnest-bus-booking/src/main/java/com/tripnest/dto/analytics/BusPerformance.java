package com.tripnest.dto.analytics;

import java.math.BigDecimal;

public record BusPerformance(String bus, long bookings, BigDecimal revenue, double utilization) {}
