# EaseMyBooking Frontend

Refactored React/Vite frontend for EaseMyBooking.

## What changed

- Kept the existing booking, owner, admin, authentication and profile flows.
- Split the previous large `main.jsx` into feature components.
- Added a dedicated API client.
- All frontend API requests now go through the API Gateway at `http://localhost:8080`.
- Added `VITE_API_BASE_URL` so the gateway can be changed without editing source code.
- Refined the UI with responsive cards, spacing, modal styling, focus states, hover states and mobile layouts.
- Kept the existing CSS class/API behavior so the backend contract remains unchanged.

## Project structure

```text
src/
  api.js
  utils.js
  App.jsx
  main.jsx
  styles.css
  components/
    Admin.jsx
    Auth.jsx
    Booking.jsx
    Bookings.jsx
    Common.jsx
    CreatePlace.jsx
    Header.jsx
    Home.jsx
    Media.jsx
    Owner.jsx
    OwnerPlaceDetails.jsx
    Profile.jsx
    Slots.jsx
```

## Run

Requirements: Node.js 18+.

```bash
npm install
npm run dev
```

Open the Vite URL shown in the terminal, normally:

`http://localhost:5173`

The frontend sends API requests to:

`http://localhost:8080`

To use another gateway URL, copy `.env.example` to `.env` and change `VITE_API_BASE_URL`.

## Backend

Make sure the EaseMyBooking API Gateway is running on port `8080` and that its CORS configuration allows the frontend origin, normally `http://localhost:5173`.
