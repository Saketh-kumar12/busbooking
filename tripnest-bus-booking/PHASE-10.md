# TripNest Phase 10 — Customer Account & Ticket Management

## Features
- Customer dashboard: `/dashboard`
- Profile update: name, phone, gender, date of birth
- Change password with current-password verification
- Booking details page
- Passenger + seat details
- Payment details
- Printable ticket page with browser Print / Save as PDF
- Existing cancellation flow retained
- Security rules extended for dashboard/profile
- Fixed duplicate BookingController statement from Phase 9
- Added missing Passenger no-argument constructor

## Test
1. Start MySQL and use the TripNest database.
2. Run `mvnw.cmd clean test`.
3. Run `mvnw.cmd spring-boot:run`.
4. Register/login as USER.
5. Open `/dashboard`.
6. Update `/profile`.
7. Change password and log in again.
8. Complete a booking.
9. Open My Bookings.
10. Open booking details.
11. Verify passengers, seats and payment.
12. Open Print Ticket and use browser Print / Save as PDF.
13. Cancel a confirmed booking and verify CANCELLED status.
