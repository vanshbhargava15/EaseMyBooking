package com.easemybooking.inventoryservice.exception;

// Distinct from NotPlaceOwnerException -- this covers a traveller acting on
// a hold/waitlist entry that belongs to a different traveller, not the
// owner-vs-place check.
public class NotResourceOwnerException extends RuntimeException {
    public NotResourceOwnerException() {
        super("This resource does not belong to you");
    }
}
