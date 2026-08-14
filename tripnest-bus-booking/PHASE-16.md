# TripNest Phase 16 — Automated Testing

Phase 16 adds a repeatable automated test foundation before final UI/UX work.

## Test layers

- Spring Boot context smoke test with an isolated H2 database
- Fare calculation unit tests
- Refund calculation unit tests
- Offer validation unit tests with Mockito
- Mock payment gateway unit tests
- Home controller MVC test

## Run all tests

Windows PowerShell:

```powershell
.\mvnw.cmd clean test
```

macOS/Linux:

```bash
./mvnw clean test
```

## Test database

The test profile uses an in-memory H2 database and never touches your MySQL database.
See `src/test/resources/application-test.properties`.

## What to verify

The test suite covers:

1. Fare calculation, tax, convenience fee and discount caps.
2. Refund percentages based on departure date.
3. Coupon normalization, inactivity and usage limits.
4. Mock payment creation and failed-payment retry reset.
5. MVC rendering of the home page.
6. Full Spring context startup against H2.

## Important entity hardening

JPA requires a no-argument constructor on entities. Phase 16 adds explicit no-arg constructors to `Bus`, `Offer`, and `Seat`, which previously only exposed parameterized constructors.

## Development workflow

Run the test suite after every business-logic change:

```text
Change code
  -> mvnw clean test
  -> fix failures
  -> run application
  -> manually test booking flow
```

Do not put real email passwords, payment secrets, or production database credentials in tests.
