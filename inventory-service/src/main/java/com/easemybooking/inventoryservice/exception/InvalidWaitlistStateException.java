package com.easemybooking.inventoryservice.exception;

public class InvalidWaitlistStateException extends RuntimeException {
    public InvalidWaitlistStateException(String message) {
        super(message);
    }
}
