package com.easemybooking.inventoryservice.scheduler;

import com.easemybooking.inventoryservice.enums.WaitlistStatus;
import com.easemybooking.inventoryservice.model.Slot;
import com.easemybooking.inventoryservice.model.WaitlistEntry;
import com.easemybooking.inventoryservice.repository.SlotRepository;
import com.easemybooking.inventoryservice.repository.WaitlistRepository;
import com.easemybooking.inventoryservice.service.impl.InventoryServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WaitlistBatchScheduler {

    private final SlotRepository slotRepository;
    private final InventoryServiceImpl inventoryService;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void triggerCutoffBatches() {
        LocalDateTime now = LocalDateTime.now();

        List<Slot> dueSlots = slotRepository.findAll().stream()
                .filter(slot -> slot.getWaitlistCutoffAt() != null)
                .filter(slot -> !Boolean.TRUE.equals(slot.getWaitlistProcessed()))
                .filter(slot -> !slot.getWaitlistCutoffAt().isAfter(now))
                .toList();

        for (Slot slot : dueSlots) {
            inventoryService.processWaitlistBatchInternal(slot.getId());
        }
    }
}
