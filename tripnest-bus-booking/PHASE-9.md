# TripNest Phase 9 — Admin Operations & Fleet Management

## Goal
Complete the admin operations layer so the admin portal can manage the fleet and operational data used by the customer booking flow.

## Included
- Bus creation with automatic seat inventory generation
- Bus status management: ACTIVE / INACTIVE / MAINTENANCE
- Route creation with distance and estimated duration
- Route activation/deactivation
- Schedule creation with fare validation
- Schedule overlap validation for the same bus
- Schedule status management
- Schedule fare editing
- Booking search from admin portal
- Admin booking cancellation with refund calculation
- Existing Phase 8 customer booking flow preserved

## Important business rules
1. A bus must have 4–100 seats.
2. Seat numbers are generated as S1, S2, ... using a 4-column layout.
3. Sleeper bus types generate SLEEPER seats; other types generate SEATER seats.
4. A route requires positive distance and a duration.
5. The same bus cannot have overlapping non-cancelled/non-completed schedules.
6. Schedule fare must be positive.
7. Admin can cancel PENDING or CONFIRMED bookings. Confirmed bookings use the existing refund policy.

## Test sequence
1. Login as admin@tripnest.com / Admin@123
2. Open /admin/buses and create a bus.
3. Verify seats are generated.
4. Open /admin/cities and add cities if needed.
5. Open /admin/routes and create a route with distance and duration.
6. Open /admin/schedules and create a schedule.
7. Try creating an overlapping schedule for the same bus; it should be rejected.
8. Open /admin/bookings and search by booking code/email.
9. Cancel a confirmed booking and verify seats are released and refund amount is calculated.

## Verification limitation
The environment used to prepare this package does not have Maven installed and could not download Maven 3.9.16 from Maven Central. Run locally with:

```powershell
.\mvnw.cmd clean test
```

then:

```powershell
.\mvnw.cmd spring-boot:run
```
