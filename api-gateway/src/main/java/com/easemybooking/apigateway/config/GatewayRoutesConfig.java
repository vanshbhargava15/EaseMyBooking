package com.easemybooking.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

/**
 * Every route here is a straight pass-through: path in, same path and body
 * forwarded to whichever service instance Eureka currently has registered
 * under that name, response forwarded back unchanged. No path is rewritten,
 * no request/response body is touched, and nothing here duplicates or
 * replaces the JWT validation each service already does for itself --
 * the Authorization header is forwarded as-is, and every downstream
 * service keeps enforcing its own @PreAuthorize rules exactly as before.
 *
 * Service names passed to lb(...) match each service's own
 * spring.application.name (see each service's application.properties) --
 * the same names their own Feign clients already use to find each other
 * through Eureka.
 *
 * /internal/bookings/** is deliberately NOT routed here. It's meant to be
 * called by payment-service directly (service-to-service, via its own
 * Feign client + Eureka -- that path never goes through this gateway
 * either, before or after adding this module), not by a browser. Once a
 * gateway is the frontend's only entry point, simply not exposing that
 * path here is what keeps it internal-only.
 */
@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouterFunction<ServerResponse> userServiceRoute() {
        RequestPredicate userPaths = path("/api/auth/**").or(path("/api/users/**"));
        return route("user-service")
                .route(userPaths, http())
                .filter(lb("userservice"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> placeServiceRoute() {
        // /api/reviews/** covers PATCH /api/reviews/{reviewId}/response,
        // which -- unlike every other review endpoint -- isn't nested
        // under /api/places/**.
        RequestPredicate placePaths = path("/api/places/**").or(path("/api/reviews/**"));
        return route("place-service")
                .route(placePaths, http())
                .filter(lb("placeservice"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceRoute() {
        // inventory-service is the one service whose paths do NOT start
        // with /api -- that's how it was already built, not something
        // this gateway changes. /places/** here (no /api prefix) is a
        // different, non-overlapping path space from place-service's
        // /api/places/** above.
        RequestPredicate inventoryPaths = path("/places/**")
                .or(path("/slots/**"))
                .or(path("/holds/**"))
                .or(path("/waitlist/**"));
        return route("inventory-service")
                .route(inventoryPaths, http())
                .filter(lb("inventoryservice"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> bookingServiceRoute() {
        return route("booking-service")
                .route(path("/api/bookings/**"), http())
                .filter(lb("bookingservice"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> paymentServiceRoute() {
        return route("payment-service")
                .route(path("/api/payments/**"), http())
                .filter(lb("paymentservice"))
                .build();
    }
}
