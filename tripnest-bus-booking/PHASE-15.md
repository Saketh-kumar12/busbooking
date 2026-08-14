# TripNest Phase 15 — Validation, Exception Handling & Security Hardening

## Goal
Make the application fail safely and show useful messages instead of raw Spring/Thymeleaf errors.

## Included
- Dedicated HTML exception handling for MVC controllers.
- Friendly 400, 403, 404, 409 and 500 error page.
- Existing REST error handler restricted to future REST/API packages.
- Missing/invalid request parameter handling.
- Stronger registration/profile/passenger validation.
- Travel-date validation and source/destination validation.
- Booking limits: maximum 10 seats per transaction.
- Schedule status/date validation before booking.
- Fare validation.
- Passenger completeness check before payment.
- Payment cannot be created until all passenger records exist.
- Ownership checks remain enforced for customer bookings/tickets/payments.
- CSRF hidden fields added to all POST Thymeleaf forms.
- `/403` and `/error` made reachable so custom error pages render correctly.
- Fixed the PDF `Content-Disposition` header syntax from Phase 14.
- Removed duplicate Thymeleaf Spring Security dependency from Maven configuration.
- Disabled the default Spring Boot Whitelabel error page.

## Local test flow

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Then test:

1. Register with an invalid email/phone/password.
2. Try searching with the same source and destination.
3. Try a past travel date.
4. Try selecting duplicate seats.
5. Try selecting more than 10 seats.
6. Try booking a non-scheduled/cancelled schedule.
7. Submit incomplete passenger information.
8. Try opening another customer's booking URL.
9. Try opening a ticket before payment confirmation.
10. Complete mock payment and download the PDF ticket.
11. Cancel a booking and verify the existing cancellation rules.
12. Visit a random URL such as `/does-not-exist` and verify the 404 page.
13. Login as a customer and open `/admin/dashboard`; verify the 403 page.

## Email
Phase 14 email configuration remains unchanged. Keep your SMTP credentials in `application.properties` locally and never commit them to Git.

## Payment
Phase 13 remains in development/mock mode by default. Razorpay credentials are not required.
