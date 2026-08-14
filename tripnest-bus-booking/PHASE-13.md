# TripNest Phase 13 — Development Payment Gateway

## Goal
Run the complete payment workflow without Razorpay credentials while keeping a clean gateway abstraction for a future Razorpay integration.

## Payment architecture
Customer -> Payment Page -> Mock Payment Gateway -> PaymentService -> Booking CONFIRMED -> Ticket -> Email

The existing `RazorpayService` remains in the project as the future external gateway implementation, but the default mode is `mock`.

## Configuration
Default:

```properties
tripnest.payment.gateway=mock
```

or environment variable:

```powershell
$env:PAYMENT_GATEWAY="mock"
```

No Razorpay account, key, webhook, or external service is required.

## Test flow
1. Start MySQL.
2. Run `./mvnw clean test` or `mvnw.cmd clean test` on Windows.
3. Start the Spring Boot application.
4. Login/register as a customer.
5. Search for a bus.
6. Select seats.
7. Enter passenger details.
8. Apply an offer if desired.
9. Open payment.
10. Select a payment method.
11. Click **Simulate Successful Payment**.
12. Verify payment becomes `SUCCESS`.
13. Verify booking becomes `CONFIRMED`.
14. Verify ticket number is generated.
15. Open My Bookings and Ticket.

## Failure test
Click **Simulate Failed Payment**. The payment becomes `FAILED` and the payment service releases the locked seats. The customer can retry the payment.

## Future Razorpay activation
When you have Razorpay Test Mode credentials, set the Razorpay environment variables and route the payment page to the existing Razorpay endpoints. Do not commit secrets to Git.
