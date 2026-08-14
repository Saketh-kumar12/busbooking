# TripNest Phase 12 — Offers, Coupons & Pricing

## Delivered
- Admin offer management: create, activate/deactivate, usage tracking.
- Strong validation for discount type, percentage limits, dates, minimum amount and usage limits.
- Customer coupon input during seat selection.
- Coupon validation is server-side against selected seats and schedule fare.
- Fixed and percentage discounts with maximum-discount protection.
- Offer usage increments only after successful payment confirmation.
- Booking stores the applied Offer and discount amount.
- Added JPA no-argument constructor to Offer.

## Test
1. Login as admin: admin@tripnest.com / Admin@123
2. Open `/admin/offers`.
3. Verify `WELCOME100`.
4. Create a percentage offer such as SAVE10: 10%, minimum ₹500, max ₹200.
5. Login as customer and search a bus.
6. Select seats and enter SAVE10.
7. Confirm passenger details and inspect payment total.
8. Complete mock payment.
9. Return to `/admin/offers` and verify usage count increased.
10. Try an expired/inactive/over-limit coupon and confirm it is rejected.

## Pricing formula
Base fare = schedule fare × seats
Discount = fixed amount OR percentage, capped by maximum discount and base fare
Tax = 5% of (base fare - discount)
Total = (base fare - discount) + tax + convenience fee
