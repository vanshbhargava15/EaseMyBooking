import React, { useEffect, useMemo, useState } from 'react';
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

  const load = () =>
    api('/api/bookings')
      .then(setItems)
      .catch(error =>
        setErr(error.message)
      )
      .finally(() =>
        setLoading(false)
      );

  useEffect(() => {
    load();

    const id = setInterval(() => {
      tick(Date.now());
      load();
    }, 1000);

    return () =>
      clearInterval(id);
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
      await api(`/api/bookings/${bookingId}`, {
        method: 'DELETE'
      });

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
          Pending payments must be verified
          by an admin before the timer
          expires.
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
        <div className="bookinglist">
          {visibleItems.map(booking => {
            const canAct =
              booking.bookingStatus === 'PENDING' ||
              booking.bookingStatus === 'CONFIRMED';

            return (
              <article
                className="bookingrow"
                key={
                  booking.bookingId
                }
              >
                <div className="bookingicon">
                  <Ticket />
                </div>

                <div className="bookingmain">
                  <div>
                    <h3>
                      Booking #
                      {String(
                        booking.bookingId
                      ).slice(
                        0,
                        8
                      )}
                    </h3>

                    <span>
                      {dateLabel(
                        booking.visitDate
                      )}{' '}
                      ·{' '}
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
                      {booking.numberOfAdults !== 1 ? 's' : ''} ·{' '}
                      {booking.numberOfChildren} Child
                      {booking.numberOfChildren !== 1 ? 'ren' : ''} ·{' '}
                      {booking.numberOfSeniorCitizens} Senior
                      {booking.numberOfSeniorCitizens !== 1 ? 's' : ''}
                    </div>

                    <code
                      className="fullid"
                      title="Click to select, then copy"
                      onClick={event =>
                        window
                          .getSelection()
                          .selectAllChildren(
                            event.target
                          )
                      }
                    >
                      {booking.bookingId}
                    </code>

                    {booking.bookingStatus ===
                      'PENDING' &&
                      booking.paymentExpiresAt && (
                        <div className="bookingtimer">
                          Payment verification
                          time left:{' '}

                          <b>
                            {countdown(
                              booking
                            )}
                          </b>
                        </div>
                      )}

                    {booking.bookingStatus ===
                      'FAILED' && (
                        <div className="bookingfailed">
                          Payment not verified
                          in time. Booking
                          failed.
                        </div>
                      )}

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
                          {booking.bookingStatus ===
                            'PENDING' && (
                            <button
                              type="button"
                              className="primary"
                              disabled={
                                remaining(booking) <= 0
                              }
                              onClick={() =>
                                setPayingBooking(booking)
                              }
                            >
                              Confirm booking
                            </button>
                          )}

                          <button
                            type="button"
                            className="reject"
                            disabled={
                              cancellingId ===
                              booking.bookingId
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
                              : 'Cancel booking'}
                          </button>
                        </>
                      )}
                    </div>
                  </div>

                  <strong>
                    {money(
                      booking.totalAmount
                    )}
                  </strong>
                </div>

                <span
                  className={`status ${String(booking.bookingStatus || '').toLowerCase()}`}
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
      ) : (
        <Empty
          title="No bookings yet"
          text="Choose a place from Explore to start."
        />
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
