package com.easemybooking.bookingservice.provider;

import com.easemybooking.bookingservice.dto.SlotDetailsResponseDTO;

import java.util.UUID;

public interface SlotDataProvider {

    SlotDetailsResponseDTO getSlotDetails(UUID slotId);
    void updateBookedCount(UUID slotId, int numberOfTickets);
}