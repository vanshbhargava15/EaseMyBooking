package com.easemybooking.inventoryservice.model;

import com.easemybooking.inventoryservice.enums.SlotStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private String placeId;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private Integer totalCapacity;

    // Confirmed bookings only. Incremented when a hold is CONFIRMED,
    // decremented when a confirmed booking is later cancelled.
    @Column(nullable = false)
    private Integer bookedCount;

    // Sum of quantities across all currently ACTIVE holds on this slot.
    // Kept as a running counter (rather than computed via a join every
    // read) so availability checks are a single fast column read.
    @Column(nullable = false)
    private Integer heldCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status;

    // Quarantine bucket: capacity freed by cancellations while an active
    // waitlist exists, held back from public booking until the batch
    // allocation runs at waitlistCutoffAt. See getAvailableCount() below --
    // this is subtracted from public availability, not just booked/held.
    @Column(nullable = false)
    private Integer reservedForWaitlist;

    // Owner-set deadline (per slot, at creation time) after which no more
    // cancellations feed the waitlist pool -- the batch runs once, exactly
    // at this point. Nullable: a slot with no cutoff set simply never
    // quarantines freed seats (falls back to instant public release).
    private LocalDateTime waitlistCutoffAt;

    @Column(precision = 12, scale = 2)
    private BigDecimal waitlistPricePerReservation;
    // Guarantees the batch runs exactly once per slot.
    @Column(nullable = false)
    private Boolean waitlistProcessed;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Optimistic locking — protects updates that read-then-write in Java
    // (e.g. PUT /slots/{id} changing capacity). NOTE: the hold/confirm/
    // release operations below do NOT rely on this — they use atomic
    // conditional UPDATE queries instead, which is the correct approach
    // under high concurrency (see SlotRepository for why).
    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.bookedCount == null) this.bookedCount = 0;
        if (this.heldCount == null) this.heldCount = 0;
        if (this.reservedForWaitlist == null) this.reservedForWaitlist = 0;
        if (this.waitlistProcessed == null) this.waitlistProcessed = false;
        if (this.status == null) this.status = SlotStatus.OPEN;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Derived value — never stored. See the comment on SlotStatus.
    // reservedForWaitlist is subtracted here deliberately: seats sitting
    // in quarantine are NOT publicly bookable, even though they aren't
    // "held" or "booked" in the ordinary sense either.
    @Transient
    public int getAvailableCount() {
        return totalCapacity - bookedCount - heldCount - reservedForWaitlist;
    }
}
