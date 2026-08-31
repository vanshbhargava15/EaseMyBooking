package com.easemybooking.inventoryservice.repository;

import com.easemybooking.inventoryservice.enums.WaitlistStatus;
import com.easemybooking.inventoryservice.model.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, UUID> {

    List<WaitlistEntry> findBySlotIdAndStatusOrderByCreatedAtAsc(UUID slotId, WaitlistStatus status);

    List<WaitlistEntry> findByUserIdOrderByCreatedAtDesc(String userId);

    boolean existsBySlotIdAndStatusIn(UUID slotId, List<WaitlistStatus> statuses);

    List<WaitlistEntry> findByStatusAndDecisionExpiresAtBefore(
            WaitlistStatus status,
            LocalDateTime cutoff);
}
