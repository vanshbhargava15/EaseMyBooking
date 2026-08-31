package com.easemybooking.inventoryservice.enums;

public enum WaitlistStatus {
    WAITING,               // still in queue, not yet processed
    PENDING_DECISION,      // batch offered a partial amount; awaiting user's accept/decline
    FULFILLED,             // got their full requestedQuantity
    PARTIALLY_FULFILLED,   // accepted a partial amount (less than requested)
    NOT_FULFILLED          // declined the partial offer, or it timed out
}