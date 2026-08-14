# TripNest Phase 17 — Final UI/UX

Built directly from the Phase 16 automated-testing project.

## Scope
- Responsive TripNest customer shell and landing page
- Consistent typography, colors, cards, forms, tables, buttons and status badges
- Responsive admin navigation/sidebar
- Mobile/tablet behavior
- Shared CSS under `src/main/resources/static/css/tripnest.css`
- Shared JavaScript under `src/main/resources/static/js/tripnest.js`
- Preserved existing controllers, services, repositories, entities, security and tests
- Added confirmation protection for cancellation forms

## Run
```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

No Razorpay credentials are required because Phase 13 remains in mock payment mode. Configure Gmail SMTP in `application.properties` only if email delivery is enabled.
