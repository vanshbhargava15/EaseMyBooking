package com.easemybooking.inventoryservice.repository;

import com.easemybooking.inventoryservice.enums.HoldStatus;
import com.easemybooking.inventoryservice.model.SlotHold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface SlotHoldRepository extends JpaRepository<SlotHold, UUID> {

    // Used by the expiry scheduler to find holds whose TTL has passed.
    List<SlotHold> findByStatusAndExpiresAtBefore(HoldStatus status, LocalDateTime cutoff);
}
