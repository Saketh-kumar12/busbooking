package com.tripnest.dto.analytics;

import java.math.BigDecimal;

public record RoutePerformance(String route, long bookings, BigDecimal revenue) {}
