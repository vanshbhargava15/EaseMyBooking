package com.easemybooking.bookingservice.provider;

import com.easemybooking.bookingservice.client.PlaceRemoteResponse;
import com.easemybooking.bookingservice.client.PlaceServiceClient;
import com.easemybooking.bookingservice.dto.PlaceDetailsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MockPlaceDataProvider implements PlaceDataProvider {

    private final PlaceServiceClient placeServiceClient;

    @Override
    public PlaceDetailsResponseDTO getPlaceDetails(UUID placeId) {
        PlaceRemoteResponse place = placeServiceClient.getPlaceById(placeId);
        return PlaceDetailsResponseDTO.builder()
                .placeId(place.getPlaceId())
                .adultPrice(place.getAdultTicketPrice())
                .childrenPrice(place.getChildTicketPrice() != null ? place.getChildTicketPrice() : place.getAdultTicketPrice())
                .seniorCitizenPrice(place.getSeniorTicketPrice() != null ? place.getSeniorTicketPrice() : place.getAdultTicketPrice())
                .build();
    }
}
