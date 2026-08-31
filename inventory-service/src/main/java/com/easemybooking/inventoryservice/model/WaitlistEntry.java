package com.easemybooking.inventoryservice.model;

import com.easemybooking.inventoryservice.enums.WaitlistStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "waitlist_entries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WaitlistEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private UUID slotId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private Integer requestedQuantity;

    // If false: this person wants all-or-nothing -- the batch will pause
    // and ask them (PENDING_DECISION) rather than silently giving less.
    @Column(nullable = false)
    private Boolean allowPartial;

    @Column(precision = 12, scale = 2)
    private BigDecimal pricePerReservation;

    @Column(precision = 12, scale = 2)
    private BigDecimal amountPaid;

    @Column(precision = 12, scale = 2)
    private BigDecimal finalAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal refundAmount;

    private UUID paymentId;

    private UUID bookingId;

    // What they actually ended up with. Null until resolved one way or
    // another (FULFILLED / PARTIALLY_FULFILLED / NOT_FULFILLED).
    private Integer allocatedQuantity;

    private UUID allocationHoldId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WaitlistStatus status;

    // Only set while status == PENDING_DECISION -- if the user doesn't
    // respond by this time, the scheduler treats it as a decline so the
    // queue isn't blocked indefinitely by one unresponsive person.
    private LocalDateTime decisionExpiresAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt; // also doubles as queue order (FIFO)

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) this.status = WaitlistStatus.WAITING;
        if (this.allowPartial == null) this.allowPartial = false;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
