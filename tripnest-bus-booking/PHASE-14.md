# TripNest Phase 14 — PDF E-Ticket + Email Notification

## Features
- PDF e-ticket generated with Apache PDFBox.
- Authenticated customer PDF download endpoint.
- Browser print action.
- PDF includes ticket number, booking code, route, departure/arrival, bus/operator, passengers, seats, fare and payment details.
- Successful payment already generates the ticket through `PaymentService`.
- Confirmation email attaches the generated PDF when mail is enabled.
- Email is disabled by default, so no SMTP credentials are required for development.

## Development

Keep:

```properties
tripnest.mail.enabled=false
```

Complete a Phase 13 mock payment, then open **My Bookings -> Ticket -> Download PDF Ticket**.

## Optional Gmail SMTP later

```powershell
$env:TRIPNEST_MAIL_ENABLED="true"
$env:TRIPNEST_MAIL_USERNAME="your-email@gmail.com"
$env:TRIPNEST_MAIL_PASSWORD="your-gmail-app-password"
$env:TRIPNEST_MAIL_FROM="your-email@gmail.com"
```

Use a Gmail App Password, not your normal account password.

## Test sequence

1. Start MySQL.
2. Start Spring Boot.
3. Login/register.
4. Search a bus and select seats.
5. Enter passenger details.
6. Use Phase 13 mock payment and simulate success.
7. Confirm booking.
8. Open My Bookings.
9. Open Ticket.
10. Download PDF.
11. Verify route, bus, passenger/seat, fare and payment details.
12. Verify browser print.
13. With mail disabled, confirm the booking still succeeds and email is skipped in the log.
14. Later enable SMTP and verify the email contains the PDF attachment.

## Endpoint

`GET /my-bookings/{bookingId}/ticket/download`

The endpoint requires authentication and verifies that the current user owns the booking.


## Phase 14.1 changes

- Gmail SMTP credentials can now be entered directly in `src/main/resources/application.properties`.
- `tripnest.mail.enabled=true` is enabled by default.
- Replace `YOUR_EMAIL@gmail.com` and `YOUR_GMAIL_APP_PASSWORD` before testing email.
- Use a Gmail App Password, not the normal Gmail password.
- Fixed the PDF download endpoint and Thymeleaf download link.
- PDF download is restricted to confirmed bookings owned by the logged-in customer.
- Fixed `registrationNumber` references to the actual `Bus.busNumber` property.
- Email failures never roll back a successful booking.
