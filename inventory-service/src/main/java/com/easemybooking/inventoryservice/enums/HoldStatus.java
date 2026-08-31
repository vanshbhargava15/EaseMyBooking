package com.easemybooking.inventoryservice.enums;

public enum HoldStatus {
    ACTIVE,     // currently reserving inventory during checkout
    CONFIRMED,  // payment succeeded -> Booking Service confirmed this hold
    RELEASED,   // explicitly released (user abandoned checkout, payment failed)
    EXPIRED     // TTL passed without confirmation -> auto-released by scheduler
}
