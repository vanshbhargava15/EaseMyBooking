package com.easemybooking.inventoryservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "placeservice" is resolved through Eureka -- matches spring.application.name
// in place-service's own application.properties. No host/port hardcoded.
@FeignClient(name = "placeservice")
public interface PlaceServiceClient {

    @GetMapping("/api/places/{placeId}")
    PlaceDTO getPlaceById(@PathVariable("placeId") String placeId);
}
