# Phase 15 Quick Start

TripNest Phase 15 adds validation, exception handling and security hardening on top of Phase 14.

### Start

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

### Important

- MySQL must be running.
- Email is configured in `application.properties`.
- Payment gateway defaults to `mock`.
- Razorpay credentials are optional.
- Do not commit Gmail App Passwords, database passwords or Razorpay secrets.

### Error pages

- `/403` — forbidden
- `/error` — application error dispatcher
- 404 — missing route
- 400 — invalid request
- 409 — business/state conflict
- 500 — unexpected server error
