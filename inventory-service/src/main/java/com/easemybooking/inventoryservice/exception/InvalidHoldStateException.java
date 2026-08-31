package com.easemybooking.inventoryservice.exception;

public class InvalidHoldStateException extends RuntimeException {
    public InvalidHoldStateException(String message) {
        super(message);
    }
}
