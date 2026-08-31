package com.easemybooking.inventoryservice.scheduler;

import com.easemybooking.inventoryservice.enums.HoldStatus;
import com.easemybooking.inventoryservice.model.SlotHold;
import com.easemybooking.inventoryservice.repository.SlotHoldRepository;
import com.easemybooking.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class HoldExpiryScheduler {

    private final SlotHoldRepository slotHoldRepository;
    private final InventoryService inventoryService;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void releaseExpiredHolds() {
        List<SlotHold> expired = slotHoldRepository
                .findByStatusAndExpiresAtBefore(
                        HoldStatus.ACTIVE, LocalDateTime.now());

        for (SlotHold hold : expired) {
            inventoryService.releaseHold(hold.getId());

            SlotHold refreshed = slotHoldRepository.findById(hold.getId()).orElse(null);
            if (refreshed != null) {
                refreshed.setStatus(HoldStatus.EXPIRED);
                slotHoldRepository.save(refreshed);
            }
        }
    }
}
