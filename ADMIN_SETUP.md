# Admin setup

Admin is intentionally not available as a role on the normal registration form.

## Create an admin

Set the user-service environment variable before starting the user service:

```bash
ADMIN_CREATION_PASSWORD=your-special-admin-creation-password
```

Then call the hidden endpoint:

```http
POST /api/auth/register-admin
Content-Type: application/json

{
  "username": "admin",
  "email": "admin@example.com",
  "phone": "9999999999",
  "password": "your-admin-login-password",
  "fullName": "System Administrator",
  "adminCreationPassword": "your-special-admin-creation-password"
}
```

The account is stored in the existing `users_service` table with `ADMIN` as its role. The special creation password is never returned to the client.

## Admin capabilities

- Approve pending owner properties.
- Reject pending properties.
- Put an approved property on `HOLD` so it disappears from the public listing.
- Release a held property back to `APPROVED`.
- Revisit rejected submissions and approve them later.
- View all property states in the admin dashboard.
- Manually confirm a booking's payment (`PATCH /api/payments/{bookingId}/admin-confirm`) — for payments taken outside the app (bank transfer, cash), available from the Admin dashboard's "Manually confirm a payment" panel. Only works while the booking is still `PENDING` and within the configured confirmation window (see `BookingServiceImpl`); after that the inventory hold has likely already expired. The full booking ID it needs is shown (click to select/copy) on the traveller's own "My bookings" page — the short `#xxxxxxxx` label shown elsewhere is a display name only, not a valid ID to enter here.

## Property visibility

The public `GET /api/places` endpoint now returns only `APPROVED` properties. Owners and admins use their protected endpoints to see properties that are still pending, rejected, or held.
