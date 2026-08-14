# TripNest Phase 11 — Admin Analytics & Revenue

## What was added

- Operations dashboard upgraded with KPI cards.
- Full `/admin/analytics` page with custom date range.
- Booking KPIs: total, confirmed, cancelled, pending.
- Revenue for selected date range.
- Registered users, active buses and scheduled trips.
- Seat utilization metric.
- Daily confirmed-booking/revenue trend.
- Monthly confirmed-booking/revenue trend.
- Top route performance.
- Bus performance and utilization.
- New analytics DTOs and `AnalyticsService`.
- Booking-seat analytics repository queries.

## Main URLs

- `/admin/dashboard`
- `/admin/analytics`

## Test sequence

1. Start MySQL.
2. Start Spring Boot.
3. Login as admin.
4. Open `/admin/dashboard`.
5. Verify KPI cards.
6. Create or use a customer account.
7. Complete at least one successful booking.
8. Return to admin dashboard and verify confirmed booking/revenue.
9. Open `/admin/analytics`.
10. Change From/To dates and apply the filter.
11. Verify daily trend, route performance and bus performance.
12. Cancel a booking and verify the cancelled KPI changes.

## Important note

The environment used to prepare this phase could not download Maven 3.9.16 from Maven Central, so a Maven compile was not possible here. Run locally with:

```powershell
.\mvnw.cmd clean test
```

then:

```powershell
.\mvnw.cmd spring-boot:run
```
