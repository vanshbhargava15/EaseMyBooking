package com.easemybooking.bookingservice.provider;

import com.easemybooking.bookingservice.dto.PlaceDetailsResponseDTO;

import java.util.UUID;

public interface PlaceDataProvider {
    PlaceDetailsResponseDTO getPlaceDetails(UUID placeId);
}