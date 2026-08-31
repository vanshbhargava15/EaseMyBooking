package com.easemybooking.inventoryservice.exception;

public class PlaceNotFoundException extends RuntimeException {
    public PlaceNotFoundException(String placeId) {
        super("Place not found with id: " + placeId);
    }
}
