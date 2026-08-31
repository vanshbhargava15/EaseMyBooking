# Waitlist Payment + FIFO Allocation Update

This package contains the backend changes for paid waitlists. Frontend is intentionally excluded.

## Flow

1. Owner creates a slot with `waitlistCutoffAt` and `waitlistPricePerReservation`.
2. Traveller calls `POST /slots/{slotId}/waitlist` with `requestedQuantity` and `allowPartial`.
3. Inventory snapshots the price, calculates the amount, creates the waitlist entry, and internally creates a pending waitlist booking.
4. Frontend uses the returned `bookingId` with the existing `POST /api/payments`.
5. Payment Service marks the payment successful but does not confirm the waitlist booking yet. It notifies Inventory with the payment id and amount.
6. At cutoff, Inventory processes FIFO using `reservedForWaitlist`.
7. Full allocation: Inventory confirms the existing hold and finalizes the waitlist booking.
8. Partial allocation: Inventory calculates the final amount, requests a refund through Payment Service, then finalizes the booking with the allocated quantity.
9. No allocation: Inventory fails the pending waitlist booking and refunds the full paid amount.
10. Confirmed allocated tickets are returned by the normal Booking Service `GET /api/bookings` endpoint.

## Owner slot payload

```json
{
  "startTime": "2026-08-30T10:00:00",
  "endTime": "2026-08-30T12:00:00",
  "totalCapacity": 20,
  "waitlistCutoffAt": "2026-08-30T08:00:00",
  "waitlistPricePerReservation": 500
}
```

## Traveller waitlist payload

```json
{
  "requestedQuantity": 4,
  "allowPartial": true
}
```

The response contains `pricePerReservation`, `amountPaid`, `finalAmount`, `refundAmount`, `bookingId`, and `paymentId`. `amountPaid` remains zero until Payment Service succeeds.

## Payment

Use the existing endpoint:

`POST /api/payments`

```json
{
  "bookingId": "<bookingId returned by waitlist join>",
  "paymentMethod": "UPI",
  "totalAmount": 2000
}
```

## Internal service APIs

These are protected by `X-Internal-Secret` and are not intended for the frontend:

- Booking: `POST /internal/bookings/waitlist`
- Booking: `PATCH /internal/bookings/waitlist/{bookingId}/confirm`
- Booking: `PATCH /internal/bookings/waitlist/{bookingId}/fail`
- Inventory: `PATCH /internal/waitlist/{waitlistEntryId}/payment-success`
- Inventory: `PATCH /internal/waitlist/{waitlistEntryId}/payment-failed`
- Payment: `POST /api/payments/internal/payments/{paymentId}/refund?amount=<amount>`

## Database

Hibernate is configured with `ddl-auto=update`. For an existing database, the important schema changes are:

```sql
ALTER TABLE payment_transactions
ADD COLUMN IF NOT EXISTS refunded_amount NUMERIC(12,2) NOT NULL DEFAULT 0;

ALTER TABLE "Bookings"
ALTER COLUMN hold_id DROP NOT NULL;
```

The current project already contains the waitlist price, waitlist payment fields, and waitlist booking fields.

## Run

Start Eureka, User, Place, Inventory, Booking, Payment, and Gateway in the existing project order. Use the service POM files with Java 21. The environment used for packaging did not have Maven installed, so the archive was source-checked (balanced Java braces and cross-file references) but not Maven-built in this environment.
