package com.easemybooking.inventoryservice.exception;

import java.util.UUID;

public class SlotNotFoundException extends RuntimeException {
    public SlotNotFoundException(UUID slotId) {
        super("Slot not found with id: " + slotId);
    }
}
