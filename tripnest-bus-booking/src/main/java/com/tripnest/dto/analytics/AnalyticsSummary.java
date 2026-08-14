package com.tripnest.dto.analytics;

import java.math.BigDecimal;

public record AnalyticsSummary(
        long totalBookings,
        long confirmedBookings,
        long cancelledBookings,
        long pendingBookings,
        BigDecimal revenue,
        long totalUsers,
        long activeBuses,
        long activeSchedules,
        double seatUtilization
) {}
