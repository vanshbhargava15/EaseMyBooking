import React, { useEffect, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { money, dateLabel, timeLabel } from '../utils';
import { Loading, Empty } from './Common';
import { PayBookingModal, BookingDetailsModal } from './Booking';

export function Bookings() {
  const [
    items,
    setItems
  ] = useState([]);

  const [
    loading,
    setLoading
  ] = useState(true);

  const [
    err,
    setErr
  ] = useState('');

  const [, tick] =
    useState(0);

  const [payingBooking, setPayingBooking] = useState(null);
  const [detailsBooking, setDetailsBooking] = useState(null);
  const [detailsSlot, setDetailsSlot] = useState(null);
  const [detailsLoading, setDetailsLoading] = useState(false);
  const [cancellingId, setCancellingId] = useState('');
  const [actionErr, setActionErr] = useState('');
  const [placesById, setPlacesById] = useState({});
  const [slotsById, setSlotsById] = useState({});

  const load = async () => {
    try {
      const [bookingsData, placesData] = await Promise.all([
        api('/api/bookings'),
        api('/api/places')
      ]);

      const bookings = Array.isArray(bookingsData) ? bookingsData : [];
      const places = Array.isArray(placesData) ? placesData : [];

      setItems(bookings);
      setPlacesById(
        Object.fromEntries(
          places.map(place => [String(place.placeId), place])
        )
      );

      const uniqueSlotIds = [...new Set(bookings.map(booking => booking.slotId).filter(Boolean))];
      const slotResults = await Promise.all(
        uniqueSlotIds.map(async slotId => {
          try {
            const slot = await api(`/slots/${slotId}`);
            return [String(slotId), slot];
          } catch {
            return [String(slotId), null];
          }
        })
      );

      setSlotsById(Object.fromEntries(slotResults));
    } catch (error) {
      setErr(error.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();

    const id = setInterval(() => {
      tick(Date.now());
    }, 1000);

    return () => clearInterval(id);
  }, []);

  const remaining = booking =>
    booking.bookingStatus ===
      'PENDING' &&
    booking.paymentExpiresAt
      ? Math.max(
          0,
          new Date(
            booking.paymentExpiresAt
          ).getTime() - Date.now()
        )
      : 0;

  const countdown = booking => {
    const milliseconds =
      remaining(booking);

    const total =
      Math.ceil(
        milliseconds / 1000
      );

    return `${String(
      Math.floor(total / 60)
    ).padStart(
      2,
      '0'
    )}:${String(
      total % 60
    ).padStart(
      2,
      '0'
    )}`;
  };

  const cancelBooking = async bookingId => {
    const booking = items.find(
      item =>
        item.bookingId === bookingId
    );

    if (
      booking &&
      !isCancellationAllowed(booking)
    ) {
      setActionErr(
        'Cancellation is no longer allowed because the waitlist cutoff has passed.'
      );

      return;
    }

    if (
      !window.confirm(
        'Cancel this booking? This cannot be undone.'
      )
    ) {
      return;
    }

    setCancellingId(bookingId);
    setActionErr('');

    try {
      await api(
        `/api/bookings/${bookingId}`,
        {
          method: 'DELETE'
        }
      );

      await load();
    } catch (error) {
      setActionErr(error.message);
    } finally {
      setCancellingId('');
    }

  };

  const visibleItems = (Array.isArray(items) ? items : []).filter(booking =>
    !booking.waitlistBooking ||
    booking.bookingStatus === 'CONFIRMED'
  );
    const isCancellationAllowed = booking => {
      const slot = slotsById[String(booking.slotId)];

      // If the slot has no waitlist cutoff,
      // cancellation follows the normal rules.
      if (!slot?.waitlistCutoffAt) {
        return true;
      }

      const cutoffTime = new Date(
        slot.waitlistCutoffAt
      ).getTime();

      return Date.now() < cutoffTime;
    };

  const isActiveBooking = booking => {
    // Failed, cancelled and other non-successful bookings always belong in Past.
    if (booking.bookingStatus !== 'PENDING' && booking.bookingStatus !== 'CONFIRMED') {
      return false;
    }

    const slot = slotsById[String(booking.slotId)];
    if (slot?.endTime) {
      return new Date(slot.endTime).getTime() > Date.now();
    }

    // If slot data is temporarily unavailable, use the visit date as a safe fallback.
    return new Date(`${booking.visitDate}T23:59:59`).getTime() > Date.now();
  };

  const activeBookings = visibleItems.filter(isActiveBooking);
  const pastBookings = visibleItems.filter(booking => !isActiveBooking(booking));

  const placeName = booking =>
    placesById[String(booking.placeId)]?.name || 'Place';
//     const isCancellationAllowed = booking => {
//       const slot = slotsById[String(booking.slotId)];
//
//       // If slot or cutoff is not available,
//       // keep the normal cancellation behavior.
//       if (!slot?.waitlistCutoffAt) {
//         return true;
//       }
//
//       const cutoffTime = new Date(
//         slot.waitlistCutoffAt
//       ).getTime();
//
//       return Date.now() < cutoffTime;
//     };
  const renderBookingList = bookings => (
    <div className="bookinglist">
      {bookings.map(booking => {
          const isActive = isActiveBooking(booking);
        const canAct =isActive &&
                          (
                            booking.bookingStatus === 'PENDING' ||
                            booking.bookingStatus === 'CONFIRMED'
                          );
        const slot =
          slotsById[String(booking.slotId)];

        const cancellationAllowed =
          isCancellationAllowed(booking);

        return (
          <article
            className="bookingrow"
            key={booking.bookingId}
          >
            <div className="bookingicon">
              <Ticket />
            </div>

            <div className="bookingmain">
              <div>
                <h3>
                  {placeName(booking)}
                </h3>

                <span>
                  {dateLabel(booking.visitDate)}
                  {' · '}
                  {booking.numberOfAdults +
                    booking.numberOfChildren +
                    booking.numberOfSeniorCitizens}{' '}
                  tickets
                </span>

                <div
                  className="muted"
                  style={{
                    marginTop: 4,
                    fontSize: 13
                  }}
                >
                  {booking.numberOfAdults} Adult
                  {booking.numberOfAdults !== 1
                    ? 's'
                    : ''}

                  {' · '}

                  {booking.numberOfChildren} Child
                  {booking.numberOfChildren !== 1
                    ? 'ren'
                    : ''}

                  {' · '}

                  {booking.numberOfSeniorCitizens} Senior
                  {booking.numberOfSeniorCitizens !== 1
                    ? 's'
                    : ''}
                </div>

                {/* PAYMENT COUNTDOWN */}

                {booking.bookingStatus === 'PENDING' &&
                  booking.paymentExpiresAt && (
                    <div className="bookingtimer">
                      Payment verification time left:{' '}
                      <b>
                        {countdown(booking)}
                      </b>
                    </div>
                  )}

                {/* FAILED BOOKING */}

                {booking.bookingStatus === 'FAILED' && (
                  <div className="bookingfailed">
                    Payment not verified in time.
                    Booking failed.
                  </div>
                )}

                {/* WAITLIST CUTOFF INFORMATION */}

                {slot?.waitlistCutoffAt && (
                  <div
                    className="muted"
                    style={{
                      marginTop: 8,
                      fontSize: 13
                    }}
                  >
                    Cancellation available until{' '}

                    <b>
                      {new Date(
                        slot.waitlistCutoffAt
                      ).toLocaleString(
                        'en-IN',
                        {
                          dateStyle: 'medium',
                          timeStyle: 'short'
                        }
                      )}
                    </b>
                  </div>
                )}

                {/* CUTOFF PASSED MESSAGE */}

                {slot?.waitlistCutoffAt &&
                  !cancellationAllowed &&
                  canAct && (
                    <div
                      className="bookingfailed"
                      style={{
                        marginTop: 8
                      }}
                    >
                      Waitlist cutoff has passed.
                      This booking can no longer
                      be cancelled.
                    </div>
                  )}

                {/* ACTION BUTTONS */}

                <div
                  style={{
                    display: 'flex',
                    gap: 8,
                    marginTop: 10,
                    flexWrap: 'wrap'
                  }}
                >
                  <button
                    type="button"
                    className="secondary"
                    onClick={() =>
                      openDetails(booking)
                    }
                  >
                    View details
                  </button>

                  {canAct && (
                    <>
                      {/* PENDING PAYMENT */}

                      {booking.bookingStatus ===
                        'PENDING' && (
                        <button
                          type="button"
                          className="primary"
                          disabled={
                            remaining(booking) <= 0
                          }
                          onClick={() =>
                            setPayingBooking(
                              booking
                            )
                          }
                        >
                          Confirm booking
                        </button>
                      )}

                      {/* CANCEL BOOKING */}

                      <button
                        type="button"
                        className="reject"
                        disabled={
                          cancellingId ===
                            booking.bookingId ||
                          !cancellationAllowed
                        }
                        onClick={() =>
                          cancelBooking(
                            booking.bookingId
                          )
                        }
                      >
                        {cancellingId ===
                        booking.bookingId
                          ? 'Cancelling…'
                          : !cancellationAllowed
                            ? 'Cancellation closed'
                            : 'Cancel booking'}
                      </button>
                    </>
                  )}
                </div>
              </div>

              <strong>
                {money(booking.totalAmount)}
              </strong>
            </div>

            <span
              className={`status ${String(
                booking.bookingStatus || ''
              ).toLowerCase()}`}
            >
              {booking.bookingStatus ===
              'CONFIRMED'
                ? 'BOOKED'
                : booking.bookingStatus}
            </span>
          </article>
        );
      })}
    </div>
  );
{/*                 const slot = slotsById[String(booking.slotId)]; */}


//                 </div>
//               </div>
//               <strong>{money(booking.totalAmount)}</strong>
//             </div>
//             <span className={`status ${String(booking.bookingStatus || '').toLowerCase()}`}>
//               {booking.bookingStatus === 'CONFIRMED' ? 'BOOKED' : booking.bookingStatus}
//             </span>
//           </article>
//         );
//       })}
//     </div>
//   );

  const openDetails = async booking => {
    setDetailsBooking(booking);
    setDetailsSlot(null);
    setDetailsLoading(true);

    try {
      const slot = await api(`/slots/${booking.slotId}`);

      setDetailsSlot(
        `${timeLabel(slot.startTime)} - ${timeLabel(slot.endTime)}`
      );
    } catch {
      // If the slot lookup fails for any reason, the modal still shows
      // every other detail -- slot time just falls back to "Not available".
      setDetailsSlot(null);
    } finally {
      setDetailsLoading(false);
    }
  };

  return (
    <>
      <section className="pagetitle">
        <p className="eyebrow">
          TRAVELLER
        </p>

        <h1>
          My bookings
        </h1>

        <p>

        </p>
      </section>

      {err && (
        <div className="error">
          {err}
        </div>
      )}

      {actionErr && (
        <div className="error">
          {actionErr}
        </div>
      )}

      {loading ? (
        <Loading />
      ) : visibleItems.length ? (
        <div className="bookingscolumns">
          <section className="bookingcolumn">
            <div className="bookingcolumnhead">
              <h2>Active bookings</h2>
              <span>{activeBookings.length}</span>
            </div>
            {activeBookings.length ? renderBookingList(activeBookings) : (
              <Empty title="No active bookings" text="Bookings with a slot that is still upcoming or in progress will appear here." />
            )}
          </section>
          <section className="bookingcolumn">
            <div className="bookingcolumnhead">
              <h2>Past bookings</h2>
              <span>{pastBookings.length}</span>
            </div>
            {pastBookings.length ? renderBookingList(pastBookings) : (
              <Empty title="No past bookings" text="Completed, failed and previous bookings will appear here." />
            )}
          </section>
        </div>
      ) : (
        <Empty title="No bookings yet" text="Choose a place from Explore to start." />
      )}

      {payingBooking && (
        <PayBookingModal
          booking={payingBooking}
          close={() => setPayingBooking(null)}
          done={() => {
            setPayingBooking(null);
            load();
          }}
        />
      )}

      {detailsBooking && (
        <BookingDetailsModal
          booking={detailsBooking}
          slotTime={
            detailsLoading ? 'Loading…' : detailsSlot
          }
          close={() => {
            setDetailsBooking(null);
            setDetailsSlot(null);
          }}
        />
      )}
    </>
  );
}

/* =========================
   OWNER
========================= */
