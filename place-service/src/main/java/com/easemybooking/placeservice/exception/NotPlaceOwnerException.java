package com.easemybooking.placeservice.exception;

public class NotPlaceOwnerException extends RuntimeException {
    public NotPlaceOwnerException() {
        super("You do not own this place");
    }
}
