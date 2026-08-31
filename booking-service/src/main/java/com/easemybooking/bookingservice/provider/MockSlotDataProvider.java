package com.easemybooking.bookingservice.provider;

import com.easemybooking.bookingservice.client.InventoryServiceClient;
//import com.easemybooking.bookingservice.client.InventorySlotClient;
import com.easemybooking.bookingservice.client.SlotRemoteResponse;
import com.easemybooking.bookingservice.dto.SlotDetailsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MockSlotDataProvider implements SlotDataProvider {

    private final InventoryServiceClient inventorySlotClient;

    @Override
    public SlotDetailsResponseDTO getSlotDetails(UUID slotId) {
        SlotRemoteResponse slot = inventorySlotClient.getSlotById(slotId);
        return SlotDetailsResponseDTO.builder()
                .slotId(slot.getId())
                .placeId(UUID.fromString(slot.getPlaceId()))
                .startTime(slot.getStartTime().toLocalTime())
                .slotStartDateTime(slot.getStartTime())
                .endTime(slot.getEndTime().toLocalTime())
                .totalCapacity(slot.getTotalCapacity())
                .bookedCount(slot.getBookedCount())
                .build();
    }

    @Override
    public void updateBookedCount(UUID slotId, int numberOfTickets) {
    }
}
