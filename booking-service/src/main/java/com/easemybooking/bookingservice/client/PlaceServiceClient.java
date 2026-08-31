package com.easemybooking.bookingservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;

@FeignClient(name = "placeservice")
public interface PlaceServiceClient {
    @GetMapping("/api/places/{placeId}")
    PlaceRemoteResponse getPlaceById(@PathVariable("placeId") UUID placeId);
}
