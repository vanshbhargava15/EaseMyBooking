package com.easemybooking.inventoryservice.repository;

import com.easemybooking.inventoryservice.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface SlotRepository extends JpaRepository<Slot, UUID> {

    List<Slot> findByPlaceIdAndStartTimeBetween(
            String placeId, LocalDateTime startOfDay, LocalDateTime endOfDay);

    // ---------------------------------------------------------------
    // ATOMIC INVENTORY OPERATIONS
    //
    // Why these exist instead of "findById -> modify in Java -> save()":
    // that read-modify-write pattern has a race window. If two requests
    // both read heldCount=8 (capacity 10) at the same instant, and both
    // try to hold 2 more seats, both would compute "8+2=10, OK" in Java
    // and both saves would succeed -> 12 seats sold against a capacity
    // of 10. @Version (optimistic locking) would catch this too, but
    // only by making the SECOND writer retry -- extra complexity for
    // no benefit when a single atomic UPDATE does the same job in one
    // round trip.
    //
    // Instead, the capacity check AND the increment happen in the same
    // SQL statement, enforced by the database itself:
    //   "increment heldCount by :qty, but ONLY IF there's still room"
    // If two requests race, the database serializes the two UPDATEs
    // (row-level locking) -- the second one re-evaluates the WHERE
    // clause against the now-updated row and correctly fails if
    // capacity ran out in between.
    // ---------------------------------------------------------------

    // Returns 1 if the hold succeeded (capacity was available), 0 if not.
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.heldCount = s.heldCount + :quantity " +
           "WHERE s.id = :slotId " +
           "AND (s.totalCapacity - s.bookedCount - s.heldCount - s.reservedForWaitlist) >= :quantity")
    int tryIncrementHeldCount(@Param("slotId") UUID slotId, @Param("quantity") int quantity);

    // Releasing a hold (explicit release, or TTL expiry) always succeeds --
    // no capacity check needed going backwards, just don't go negative.
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.heldCount = s.heldCount - :quantity " +
           "WHERE s.id = :slotId AND s.heldCount >= :quantity")
    int decrementHeldCount(@Param("slotId") UUID slotId, @Param("quantity") int quantity);

    // Confirming a hold: move quantity from heldCount to bookedCount atomically.
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.heldCount = s.heldCount - :quantity, " +
           "s.bookedCount = s.bookedCount + :quantity " +
           "WHERE s.id = :slotId AND s.heldCount >= :quantity")
    int confirmHold(@Param("slotId") UUID slotId, @Param("quantity") int quantity);

    // Cancelling an already-confirmed booking frees up bookedCount.
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.bookedCount = s.bookedCount - :quantity " +
           "WHERE s.id = :slotId AND s.bookedCount >= :quantity")
    int decrementBookedCount(@Param("slotId") UUID slotId, @Param("quantity") int quantity);

    // ---------------------------------------------------------------
    // WAITLIST QUARANTINE OPERATIONS
    //
    // Freed capacity, while an active waitlist exists, does NOT become
    // publicly bookable immediately -- it moves into reservedForWaitlist
    // instead (see Slot.getAvailableCount(), which subtracts this bucket).
    // The batch job later moves quantities OUT of this bucket and into
    // heldCount, one waitlist entry at a time, via allocateFromWaitlistPool.
    // ---------------------------------------------------------------

    // Always succeeds (no capacity ceiling going into quarantine).
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.reservedForWaitlist = s.reservedForWaitlist + :quantity " +
           "WHERE s.id = :slotId")
    void quarantineToWaitlistPool(@Param("slotId") UUID slotId, @Param("quantity") int quantity);

    // Moves quantity from the quarantine pool into a real hold for one
    // waitlist entry. Same atomic-conditional pattern as
    // tryIncrementHeldCount -- fails (0 rows) if the pool doesn't actually
    // have enough, which should only happen if there's a bug elsewhere,
    // not from legitimate concurrent use (batch processing is effectively
    // single-threaded per slot).
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.reservedForWaitlist = s.reservedForWaitlist - :quantity, " +
           "s.heldCount = s.heldCount + :quantity " +
           "WHERE s.id = :slotId AND s.reservedForWaitlist >= :quantity")
    int allocateFromWaitlistPool(@Param("slotId") UUID slotId, @Param("quantity") int quantity);

    // Called once the batch has nothing left to do for a slot (no more
    // WAITING entries, no PENDING_DECISION outstanding) -- whatever's
    // left in the quarantine pool becomes ordinary public availability.
    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.reservedForWaitlist = 0 WHERE s.id = :slotId")
    void releaseWaitlistPoolToPublic(@Param("slotId") UUID slotId);

    @Modifying
    @Transactional
    @Query("UPDATE Slot s SET s.waitlistProcessed = true WHERE s.id = :slotId")
    void markWaitlistProcessed(@Param("slotId") UUID slotId);


    @Query("""
    SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
    FROM Slot s
    WHERE s.placeId = :placeId
    AND s.startTime < :endTime
    AND s.endTime > :startTime
""")
    boolean existsOverlappingSlot(
            @Param("placeId") String placeId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
