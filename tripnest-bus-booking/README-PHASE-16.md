# TripNest Phase 16

Automated testing foundation for the TripNest Bus Booking application.

## Main additions

- JUnit 5 tests
- Mockito service tests
- MockMvc controller test
- H2 isolated integration-test database
- Spring Boot context smoke test
- JPA no-arg constructor fixes for Bus, Offer and Seat

## Command

```powershell
.\mvnw.cmd clean test
```

The test database is recreated for every test context and is separate from MySQL.

## Expected test categories

```text
TripnestBusBookingApplicationTests  -> context smoke
FareServiceTest                     -> fare/tax/discount
RefundServiceTest                   -> refund policy
OfferServiceTest                    -> coupon validation
OfferRepositoryTest                 -> JPA repository persistence
MockPaymentGatewayTest              -> payment creation/retry
HomeControllerTest                  -> MVC route rendering
```
