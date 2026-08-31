package com.easemybooking.inventoryservice.exception;

public class NotPlaceOwnerException extends RuntimeException {
    public NotPlaceOwnerException() {
        super("You do not own this place");
    }
}
