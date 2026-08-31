# EaseMyBooking Final Microservices Flow

## Services

| Service | Port | Purpose |
|---|---:|---|
| Eureka | 8761 | Service discovery |
| User | 8081 | Registration, login and JWT |
| Place | 8082 | Places and ticket prices |
| Inventory | 8083 | Slots, holds, booked/held counts and waitlist |
| Booking | 8084 | Creates PENDING bookings and owns booking state |
| Payment | 8085 | Simulated payment and booking confirmation |
| API Gateway | 8080 | Single public entry point for the frontend; routes to the 6 services above via Eureka |

## API Gateway

`api-gateway` is a thin reverse proxy in front of the services above — it
adds no business logic and changes none of their functionality. It
discovers each service through Eureka (same registry, same
`spring.application.name`s already in use) and forwards every request
unchanged. It's also the one place CORS is configured, since none of the
other services configure it themselves. Start Eureka and the other
services first, then start `api-gateway` last. See `api-gateway/README.md`
for the full routing table and run instructions.

Note: the frontend in this project currently talks to each service's own
port directly via its Vite dev-server proxy (see `frontend/vite.config.js`)
rather than going through the gateway — both work side by side. Point
`vite.config.js` at `http://localhost:8080` for every path instead of 6
different ports if you'd rather route through the gateway in development
too.

## Booking flow

1. Traveller logs in through User Service and receives a JWT.
2. Traveller selects place, date, slot and ticket counts.
3. Booking Service validates the JWT and traveller role.
4. Booking Service gets the real place price from Place Service.
5. Booking Service gets the real slot from Inventory Service.
6. Booking Service asks Inventory Service to create an inventory hold.
7. Inventory atomically increments `heldCount`.
8. Booking Service creates a `PENDING` booking with the hold id.
9. Traveller calls Payment Service.
10. Payment Service calls Booking Service.
11. Booking Service verifies that the booking belongs to the JWT user.
12. Booking Service asks Inventory Service to confirm the hold.
13. Inventory moves the quantity from `heldCount` to `bookedCount`.
14. Booking becomes `CONFIRMED`.
15. Payment becomes `SUCCESS`.

A failed payment releases the inventory hold and changes the booking to `FAILED`.

A cancellation releases an active hold or decrements `bookedCount` for a confirmed booking.

## Database setup

Use PostgreSQL with a `postgres` user whose password is `fyndna`.

```sql
CREATE DATABASE fyndna_db;
CREATE DATABASE easemybooking;
```

If the databases already exist, do not recreate them.

If your local PostgreSQL password is different, change the password in the `application.properties` files before running.

The Booking Service changed `user_id` from UUID to BIGINT because User Service issues Long user ids. If you already ran the older Booking Service and its `Bookings` table uses UUID for `user_id`, drop that old table once before starting the new Booking Service:

```sql
DROP TABLE IF EXISTS "Bookings";
```

Hibernate will recreate it.

## Run order

Start these applications in this order:

1. `eureka-server`
2. `user-service`
3. `place-service`
4. `inventory-service`
5. `booking-service`
6. `payment-service`

You can run each Spring Boot main class from IntelliJ/VS Code, or run Maven from each service folder.

Example:

```bash
cd eureka-server
mvn spring-boot:run
```

Repeat for every service directory.

## Verify Eureka

Open:

http://localhost:8761

You should see:

- USERSERVICE
- PLACESERVICE
- INVENTORYSERVICE
- BOOKINGSERVICE
- PAYMENTSERVICE

## Postman flow

### 1. Register an OWNER

`POST http://localhost:8081/api/auth/register`

```json
{
  "username": "owner1",
  "userRole": "OWNER",
  "email": "owner1@example.com",
  "phone": "9999999999",
  "password": "password123",
  "fullName": "Owner One"
}
```

Save the returned `accessToken`.

### 2. Register a TRAVELLER

`POST http://localhost:8081/api/auth/register`

```json
{
  "username": "traveller1",
  "userRole": "TRAVELLER",
  "email": "traveller1@example.com",
  "phone": "8888888888",
  "password": "password123",
  "fullName": "Traveller One"
}
```

Save this `accessToken` separately.

### 3. Login if required

Use the existing User Service login endpoint with the username and password. Use the returned traveller token for booking and payment requests.

For every protected traveller request add:

`Authorization: Bearer <TRAVELLER_TOKEN>`

### 4. Create a place as OWNER

`POST http://localhost:8082/api/places`

Header:

`Authorization: Bearer <OWNER_TOKEN>`

```json
{
  "name": "Mumbai Museum",
  "category": "MUSEUM",
  "description": "Example attraction",
  "address": "Mumbai",
  "city": "Mumbai",
  "photoUrls": [],
  "adultTicketPrice": 500,
  "childTicketPrice": 300,
  "seniorTicketPrice": 400
}
```

Copy the returned `placeId`.

If your `PlaceCategory` enum does not contain `MUSEUM`, use one of the values defined by your project.

### 5. Create a slot as OWNER

`POST http://localhost:8083/places/{placeId}/slots`

Header:

`Authorization: Bearer <OWNER_TOKEN>`

Use a future date and time.

```json
{
  "startTime": "2026-09-01T10:00:00",
  "endTime": "2026-09-01T12:00:00",
  "totalCapacity": 50,
  "waitlistCutoffAt": "2026-09-01T09:00:00"
}
```

Copy the returned slot `id`.

### 6. Check inventory

`GET http://localhost:8083/slots/{slotId}`

No JWT is required for GET.

Initially you should see:

- `bookedCount: 0`
- `heldCount: 0`
- `availableCount: 50`

### 7. Create the PENDING booking

`POST http://localhost:8084/api/bookings`

Header:

`Authorization: Bearer <TRAVELLER_TOKEN>`

```json
{
  "placeId": "{placeId}",
  "slotId": "{slotId}",
  "visitDate": "2026-09-01",
  "numberOfAdults": 2,
  "numberOfChildren": 1,
  "numberOfSeniorCitizens": 0
}
```

The response should contain:

```json
{
  "bookingStatus": "PENDING",
  "numberOfAdults": 2,
  "numberOfChildren": 1
}
```

It will also contain a `bookingId` and `holdId`.

Immediately check:

`GET http://localhost:8083/slots/{slotId}`

Now:

- `bookedCount` is still `0`
- `heldCount` is `3`
- `availableCount` is `47`

This is intentional. The traveller has reserved the seats but has not paid.

### 8. Pay

`POST http://localhost:8085/api/payments`

Header:

`Authorization: Bearer <TRAVELLER_TOKEN>`

```json
{
  "bookingId": "{bookingId}",
  "paymentMethod": "CARD",
  "simulateSuccess": true
}
```

The payment response should contain:

```json
{
  "status": "SUCCESS"
}
```

The nested booking should be `CONFIRMED`.

### 9. Check inventory after payment

`GET http://localhost:8083/slots/{slotId}`

Now:

- `bookedCount` is `3`
- `heldCount` is `0`
- `availableCount` is `47`

This proves that payment confirmation moved the inventory from held to booked.

### 10. Check booking

`GET http://localhost:8084/api/bookings/{bookingId}`

Header:

`Authorization: Bearer <TRAVELLER_TOKEN>`

Status should be:

```text
CONFIRMED
```

### 11. Test failed payment

Create another booking and call:

```json
{
  "bookingId": "{bookingId}",
  "paymentMethod": "CARD",
  "simulateSuccess": false
}
```

Expected:

- Payment = `FAILED`
- Booking = `FAILED`
- Inventory hold is released
- `heldCount` decreases

### 12. Test cancellation

For a confirmed booking:

`DELETE http://localhost:8084/api/bookings/{bookingId}`

Expected:

- Booking = `CANCELLED`
- Inventory `bookedCount` decreases
- Available capacity increases

## Important implementation detail

Do not send an `X-User-Id` header to Booking Service anymore. The authenticated JWT is the source of the traveller identity.

The JWT secret is identical across User, Place, Inventory, Booking and Payment services.

The Booking Service does not directly modify Inventory counters. Inventory owns `heldCount` and `bookedCount`, and all inventory changes go through Inventory Service.

The Payment Service does not directly modify Booking rows. It calls Booking Service, which validates ownership and confirms/releases the Inventory hold.

The payment implementation is intentionally simulated. It does not connect to Stripe/Razorpay or move real money.

# Frontend UI

A React + Vite frontend is included in `frontend/`.

## UI roles

- TRAVELLER: browse approved places, choose date, choose live slot, choose ticket quantities, create a pending booking, pay through Payment Service, and view bookings.
- OWNER: submit a place with up to four real image files, see approval status, and create inventory slots after approval.
- ADMIN: see pending owner submissions and approve/reject them.

## Minimal backend addition for approval

The existing Place Service already had `PENDING`, `APPROVED`, and `REJECTED` states but no admin endpoint to change the state. One minimal endpoint was added:

`PATCH /api/places/{placeId}/status?status=APPROVED`

or

`PATCH /api/places/{placeId}/status?status=REJECTED`

It requires an ADMIN JWT. No separate approval table or service was added.

## Image upload

The existing Place Service accepts `photoUrls` and does not expose a multipart image-upload API. To avoid changing that backend contract, the UI accepts actual image files, resizes them in the browser, converts them to data URLs, and sends those strings through the existing `photoUrls` field. No new image service is required.

## Run the frontend

1. Start PostgreSQL and create the databases required by the backend.
2. Start Eureka on `8761`.
3. Start User Service on `8081`.
4. Start Place Service on `8082`.
5. Start Inventory Service on `8083`.
6. Start Booking Service on `8084`.
7. Start Payment Service on `8085`.
8. Open a terminal in `frontend/`.
9. Run `npm install`.
10. Run `npm run dev`.
11. Open `http://localhost:5173`.

The Vite development server proxies requests to the existing Spring Boot services, so CORS changes are not required for local development.

## Recommended demo flow

1. Register a TRAVELLER account.
2. Register an OWNER account.
3. Register an ADMIN account for local demonstration purposes.
4. Log in as OWNER and add a place with photos.
5. Log in as ADMIN and approve the place.
6. Log back in as OWNER and add one or more future slots.
7. Log in as TRAVELLER.
8. Open the approved place.
9. Select a date and live slot.
10. Select adult/child/senior quantities.
11. Click `Proceed to pay`.
12. Booking Service creates `PENDING` booking and Inventory Service holds the requested tickets.
13. Click `Pay`.
14. Payment Service confirms the payment, calls Booking Service, and Booking Service confirms the inventory hold.
15. Inventory moves the tickets from `heldCount` to `bookedCount`.
16. Open `My bookings` and verify `CONFIRMED`.

## Frontend dependencies

- React
- React DOM
- Vite
- lucide-react

## Manual payment verification flow

- Traveller creates a booking and the inventory hold is created.
- Traveller clicks **I\'ve paid — submit for verification**. Payment is stored as `PENDING`.
- The traveller's My Bookings page shows a live countdown (9 minutes).
- Admin verifies the money was actually received and enters the full Booking ID in Admin Console.
- Admin approval changes the booking from `PENDING` to `CONFIRMED` (shown to travellers as **BOOKED**) and payment to `SUCCESS`.
- If the timer expires first, Booking Service marks the booking `FAILED` and releases the inventory hold; Payment Service marks the payment `FAILED`.
- Admin confirmation uses an internal service secret between Payment Service and Booking Service, so the admin JWT is not forwarded between services. This avoids the previous authentication failure while still requiring `ADMIN` at the public payment endpoint.

The verification window is configured with `app.booking.admin-confirmation-window-minutes=9` and `payment.expiry-minutes=9`.
