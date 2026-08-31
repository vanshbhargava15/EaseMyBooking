package com.easemybooking.inventoryservice.enums;

public enum SlotStatus {
    OPEN,   // owner-controlled: slot is available for booking (subject to capacity)
    CLOSED  // owner-controlled: manually disabled (e.g. maintenance, holiday)

    // NOTE: "fully booked" is deliberately NOT a stored status here.
    // Whether a slot is full is derived at read-time from
    // (totalCapacity - bookedCount - heldCount == 0), computed in the
    // service layer. Storing "BOOKED" as a manual status would go stale
    // the instant a booking is cancelled and nobody flips it back.
}
