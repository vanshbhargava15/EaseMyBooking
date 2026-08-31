package com.easemybooking.placeservice.exception;

import java.util.UUID;

public class PlaceNotFoundException extends RuntimeException {
    public PlaceNotFoundException(UUID placeId) {
        super("Place not found with id: " + placeId);
    }
}
