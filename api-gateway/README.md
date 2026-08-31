# api-gateway

A single public entry point for the frontend. It does not contain any
business logic of its own — every request is forwarded, unchanged, to
whichever of the 5 existing services already handles it. Each of those
services keeps validating its own JWT and enforcing its own `@PreAuthorize`
rules exactly as before; this module only adds routing and CORS at the edge.

## What this is (and isn't)

- **Is:** a thin reverse proxy, built with Spring Cloud Gateway (the
  WebMvc/servlet variant, to match the rest of this project's stack), that
  discovers `user-service`, `place-service`, `inventory-service`,
  `booking-service`, and `payment-service` via the same Eureka server they
  already register with, and forwards requests to whichever one owns the
  path.
- **Is:** the one place CORS is configured, since none of the 5 services
  configure it themselves — see `config/CorsConfig.java`.
- **Isn't:** a rewrite, wrapper, or replacement of any service's auth,
  validation, or business logic. No request or response body is touched.
  No existing service file was modified to build this.

## Routing table

| Path prefix | Routed to |
|---|---|
| `/api/auth/**`, `/api/users/**` | user-service |
| `/api/places/**`, `/api/reviews/**` | place-service |
| `/places/**`, `/slots/**`, `/holds/**`, `/waitlist/**` | inventory-service |
| `/api/bookings/**` | booking-service |
| `/api/payments/**` | payment-service |

`/internal/bookings/**` is deliberately **not** routed here — it's called
by payment-service directly via its own Feign client (through Eureka,
bypassing this gateway entirely, same as before this module existed), not
by a browser. Not exposing it here is what keeps it internal-only now that
the gateway is the frontend's one public door.

## How to run it alongside the existing services

1. Copy this `api-gateway` folder so it sits next to `eureka-server`,
   `user-service`, `place-service`, `inventory-service`, `booking-service`,
   and `payment-service` (as a sibling folder — there's no root/parent
   `pom.xml` tying the existing services together, so this one doesn't
   need to join one either).
2. Start `eureka-server` first, then the 5 existing services, in whatever
   order you already use.
3. Start the gateway:
   ```bash
   cd api-gateway
   mvn spring-boot:run
   ```
   It starts on **http://localhost:8080** and registers with Eureka like
   everything else. Give it a few seconds after startup for the
   LoadBalancer to pick up each service's registration before hitting a
   route for the first time — an immediate first call can 503 if Eureka
   hasn't propagated an instance yet.
4. Point your frontend at `http://localhost:8080` as its one and only API
   base URL, instead of 5 different ports.

## Testing it

Once everything is up, run the exact same requests documented in
`API_AND_ROLE_FLOWS.md`, but against `localhost:8080` instead of each
service's own port — for example:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"traveller1","password":"yourpassword"}'
```
The response is byte-for-byte identical to what you'd get calling
`user-service` directly on `:8081` — the gateway adds nothing to the body,
only forwards it.

## Adding your production frontend origin

Edit `cors.allowed-origins` in `application.properties` — it's a
comma-separated list, and the three localhost dev ports already there
(3000, 5173, 4200) cover Create React App / Vite / Angular's defaults.
Add your deployed frontend's URL alongside them, not in place of them, if
you still want to test locally later.
