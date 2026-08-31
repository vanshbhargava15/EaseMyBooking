import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { money, dateLabel, timeLabel } from '../utils';
import { Loading, Modal } from './Common';
import { ImageCarousel } from './Media';

export function Booking({
  place,
  close,
  done
}) {
    const formatLocalDate = date => {
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');

      return `${year}-${month}-${day}`;
    };
  const d0 = new Date();

  d0.setHours(
    0,
    0,
    0,
    0
  );

  const [
    date,
    setDate
  ] = useState(
    formatLocalDate(d0)
  );

  const [
    slots,
    setSlots
  ] = useState([]);

  const [
    slot,
    setSlot
  ] = useState('');

  const [
    q,
    setQ
  ] = useState({
    adult: 1,
    child: 0,
    senior: 0
  });

  const [
    waitlistQuantity,
    setWaitlistQuantity
  ] = useState(1);

  const [
    allowPartial,
    setAllowPartial
  ] = useState(true);

  const [
    loading,
    setLoading
  ] = useState(false);

  const [
    paying,
    setPaying
  ] = useState(false);

  const [
    booking,
    setBooking
  ] = useState(null);

  const [
    method,
    setMethod
  ] = useState('UPI');

  const [
    err,
    setErr
  ] = useState('');

  const dates = Array.from(
    { length: 7 },
    (_, index) => {
      const current = new Date(d0);

      current.setDate(
        current.getDate() + index
      );

      // Use local date instead of toISOString()
      // to avoid timezone shifting the date.
      const year = current.getFullYear();
      const month = String(
        current.getMonth() + 1
      ).padStart(2, '0');
      const day = String(
        current.getDate()
      ).padStart(2, '0');

      return `${year}-${month}-${day}`;
    }
  );

  const tickets =
    q.adult +
    q.child +
    q.senior;

  const total =
    q.adult *
      Number(
        place.adultTicketPrice || 0
      ) +
    q.child *
      Number(
        place.childTicketPrice ??
          place.adultTicketPrice ??
          0
      ) +
    q.senior *
      Number(
        place.seniorTicketPrice ??
          place.adultTicketPrice ??
          0
      );

  const selectedSlot = slots.find(item => item.id === slot);
  const selectedSlotFull = Boolean(selectedSlot && Number(selectedSlot.availableCount || 0) <= 0);
  const waitlistEnabled = Boolean(
    selectedSlot &&
    selectedSlotFull &&
    selectedSlot.waitlistCutoffAt &&
    new Date(selectedSlot.waitlistCutoffAt).getTime() > Date.now() &&
    !selectedSlot.waitlistProcessed &&
    selectedSlot.waitlistPricePerReservation !== null &&
    selectedSlot.waitlistPricePerReservation !== undefined &&
    Number(selectedSlot.waitlistPricePerReservation) >= 0
  );
  const waitlistPrice = Number(selectedSlot?.waitlistPricePerReservation || 0);
  const waitlistTotal = waitlistQuantity * waitlistPrice;

  useEffect(() => {
    setLoading(true);
    setErr('');
    setSlot('');

    api(
      `/places/${place.placeId}/slots?date=${date}`
    )
      .then(data => {
        const now = new Date();

        const validSlots = [...(data || [])]
          .filter(item => {
            if (!item.startTime) {
              return false;
            }

            return new Date(item.startTime) > now;
          })
          .sort(
            (a, b) =>
              new Date(a.startTime).getTime() -
              new Date(b.startTime).getTime()
          );

        setSlots(validSlots);
      })
      .catch(error =>
        setErr(error.message)
      )
      .finally(() =>
        setLoading(false)
      );
  }, [
    date,
    place.placeId
  ]);

  const create = async () => {
    if (!slot) {
      setErr(
        'Please choose a time slot.'
      );

      return;
    }

    if (!tickets) {
      setErr(
        'Choose at least one ticket.'
      );

      return;
    }

    setLoading(true);
    setErr('');

    try {
      const created =
        await api(
          '/api/bookings',
          {
            method: 'POST',

            body: JSON.stringify({
              placeId: place.placeId,
              slotId: slot,
              visitDate: date,
              numberOfAdults:
                q.adult,
              numberOfChildren:
                q.child,
              numberOfSeniorCitizens:
                q.senior
            })
          }
        );

      setBooking(created);
    } catch (error) {
                      const message = String(error.message || '');

                      if (
                        message.includes('403') ||
                        message.toLowerCase().includes('permission') ||
                        message.toLowerCase().includes('forbidden') ||
                        message.toLowerCase().includes('available')
                      ) {
                        setErr('Slots not available. Please select fewer tickets or choose another slot.');
                      } else {
                        setErr(message);
                      }
    } finally {
      setLoading(false);
    }
  };

  const pay = async () => {
    setPaying(true);
    setErr('');

    try {
      await api(
        '/api/payments',
        {
          method: 'POST',

          body: JSON.stringify({
            bookingId:
              booking.bookingId,

            paymentMethod:
              method,

            totalAmount: booking.totalAmount
          })
        }
      );

      done();
    } catch (error) {
      setErr(error.message);
    } finally {
      setPaying(false);
    }
  };

  return (
    <div className="backdrop">
      <div className="bookingmodal">
        <div className="modaltop">
          <div>
            <p className="eyebrow">
              BOOK YOUR VISIT
            </p>

            <h2>
              {place.name}
            </h2>
          </div>

          <button
            className="iconbtn"
            onClick={close}
          >
            <X />
          </button>
        </div>

        {!booking ? (
          <>
            <ImageCarousel images={place.photoUrls || []} />

            <div className="bookbody">
              <div className="bookmeta">
                <span>
                  <MapPin />
                  {place.city}
                </span>

                <span>
                  <IndianRupee />

                  From{' '}
                  {place.adultTicketPrice}
                </span>
              </div>

              <h3>
                Select date
              </h3>

              <div className="datepills">
                {dates.map(
                  (value, index) => (
                    <button
                      key={value}
                      className={
                        date === value
                          ? 'datepill active'
                          : 'datepill'
                      }
                      onClick={() =>
                        setDate(value)
                      }
                    >
                      <b>
                        {index === 0
                          ? 'Today'
                          : index === 1
                            ? 'Tomorrow'
                            : new Date(
                                `${value}T00:00:00`
                              ).getDate()}
                      </b>

                      <small>
                        {index === 0 || index === 1
                          ? dateLabel(value)
                          : new Date(
                              `${value}T00:00:00`
                            ).toLocaleDateString('en-IN', {
                              month: 'short',
                              year: 'numeric'
                            })}
                      </small>

{/*                       <small> */}
{/*                         {new Date(`${value}T00:00:00`).toLocaleDateString( */}
{/*                           'en-IN', */}
{/*                           { */}
{/*                             weekday: 'short' */}
{/*                           } */}
{/*                         )} */}
{/*                       </small> */}
                    </button>
                  )
                )}
              </div>

              <h3>
                Select time slot
              </h3>

              {loading ? (
                <div className="muted">
                  Loading live slots…
                </div>
              ) : slots.length ? (
                <div className="slotpills">
                  {slots.map(s => {
                    const isClosed = s.status === 'CLOSED';
                    const isFull = s.availableCount <= 0;

                    return (
                      <button
                        key={s.id}
                        disabled={isClosed}
                        className={
                          isClosed
                            ? 'slotpill closed'
                            : slot === s.id
                            ? 'slotpill active'
                            : isFull
                            ? 'slotpill fullslot'
                            : 'slotpill'
                        }
                        onClick={() => {
                          if (isClosed) {
                            setErr('This slot is closed and cannot be booked.');
                            return;
                          }

                          setSlot(s.id);
                          setWaitlistQuantity(1);
                          setAllowPartial(true);
                          setErr('');
                        }}
                      >
                        <b>
                          {timeLabel(s.startTime)} - {timeLabel(s.endTime)}
                        </b>

                        <span>
                          {isClosed
                            ? 'CLOSED'
                            : isFull
                            ? 'Full'
                            : `${s.availableCount} left`}
                        </span>
                      </button>
                    );
                  })}
                </div>
              ) : (
                <div className="emptySlot">
                  No slots for this date.
                </div>
              )}

              <div className="divider" />

              {selectedSlotFull ? (
                waitlistEnabled ? (
                  <div className="waitlistpanel">
                    <p className="eyebrow">WAITLIST AVAILABLE</p>
                    <h3>This slot is full</h3>
                    <p className="muted">You pay now and tickets are allocated after the waitlist cutoff at time {timeLabel(selectedSlot.waitlistCutoffAt)}</p>
                    <div className="waitlistpricecard">
                      <span>Price per reservation</span>
                      <strong>{money(waitlistPrice)}</strong>
                    </div>
                    <div className="waitlistquantity">
                      <div>
                        <span>Number of reservations</span>
                        <small>Adult/child/senior split is not required for waitlist.</small>
                      </div>
                      <div className="qtycontrol">
                        <button type="button" onClick={() => setWaitlistQuantity(Math.max(1, waitlistQuantity - 1))}><Minus size={16} /></button>
                        <strong>{waitlistQuantity}</strong>
                        <button type="button" onClick={() => setWaitlistQuantity(waitlistQuantity + 1)}><Plus size={16} /></button>
                      </div>
                    </div>
                    <label className="checkboxrow">
                      <input type="checkbox" checked={allowPartial} onChange={event => setAllowPartial(event.target.checked)} />
                      Allow partial allotment
                    </label>
                    <div className="waitlisttotal">
                      <span>Amount payable now</span>
                      <strong>{money(waitlistTotal)}</strong>
                    </div>
                  </div>
                ) : (
                  <div className="emptySlot">This slot is full and the waitlist is currently unavailable.</div>
                )
              ) : (
                <>
                  <Qty label="Adult ticket" value={q.adult} set={value => setQ({...q, adult: Math.max(0, value)})} />
                  <Qty label="Child ticket" value={q.child} set={value => setQ({...q, child: Math.max(0, value)})} />
                  <Qty label="Senior ticket" value={q.senior} set={value => setQ({...q, senior: Math.max(0, value)})} />
                </>
              )}
            </div>

            <div className="checkout">
              <div>
                <span>{selectedSlotFull ? 'Waitlist total' : 'Total'}</span>
                <strong>{money(selectedSlotFull ? waitlistTotal : total)}</strong>
              </div>
              <button
                className="primary"
                onClick={selectedSlotFull ? async () => {
                  if (!waitlistEnabled) {
                    setErr('Waitlist is not available for this slot.');
                    return;
                  }
                  setLoading(true);
                  setErr('');
                  try {
                    const waitlist = await api(`/slots/${slot}/waitlist`, {
                      method: 'POST',
                      body: JSON.stringify({ requestedQuantity: waitlistQuantity, allowPartial })
                    });
                    setBooking({
                      bookingId: waitlist.bookingId,
                      totalAmount: waitlist.amountPaid || waitlistTotal,
                      waitlist: true,
                      waitlistEntryId: waitlist.id
                    });
                  } catch (error) {
                    setErr(error.message);
                  } finally {
                    setLoading(false);
                  }
                } : create}
                disabled={loading || (selectedSlotFull && !waitlistEnabled)}
              >
                {loading ? 'Processing…' : selectedSlotFull ? 'Continue to payment' : 'Proceed to pay'}
                <ArrowRight size={17} />
              </button>
            </div>
          </>
        ) : (
          <div className="payment">
            <div className="success">
              <Check />
            </div>

            <p className="eyebrow">
              {booking.waitlist ? 'WAITLIST PAYMENT' : 'BOOKING CREATED'}
            </p>

            <h2>
              {booking.waitlist ? 'Complete payment' : 'Review & pay'}
            </h2>

            <p className="muted">
                'Your waitlist reservation has been created. Complete payment to enter waitlist. Tickets are allocated only after the waitlist cutoff.'
                {timeLabel(selectedSlot.waitlistCutoffAt)}
            </p>

            <div className="summary">
              <div>
                <span>Visit</span>

                <b>
                  {dateLabel(date)}
                </b>
              </div>

              <div>
                <span>Slot</span>

                <b>
                  {(() => {
                    const selectedSlot = slots.find(item => item.id === slot);
                    return selectedSlot
                      ? `${timeLabel(selectedSlot.startTime)} - ${timeLabel(selectedSlot.endTime)}`
                      : '-';
                  })()}
                </b>
              </div>

              <div>
                <span>Tickets</span>

                <b>{booking.waitlist ? waitlistQuantity : tickets}</b>
              </div>

              <div>
                <span>Total</span>

                <b>
                  {money(
                    booking.totalAmount
                  )}
                </b>
              </div>
            </div>

            <h3>
              Payment method
            </h3>

            <div className="payoptions">
              <button
                className={
                  method === 'UPI'
                    ? 'payoption active'
                    : 'payoption'
                }
                onClick={() =>
                  setMethod('UPI')
                }
              >
                <WalletCards />
                UPI
              </button>

              <button
                className={
                  method === 'CARD'
                    ? 'payoption active'
                    : 'payoption'
                }
                onClick={() =>
                  setMethod('CARD')
                }
              >
                <CreditCard />
                Card
              </button>
            </div>

            {err && (
              <div className="error">
                {err}
              </div>
            )}

            <button
              className="primary full"
              onClick={pay}
              disabled={paying}
            >
              {paying
                ? 'Submitting…'
                : "I've paid — submit for verification"}
            </button>
          </div>
        )}

        {err && !booking && (
          <div className="modalerror">
            {err}
          </div>
        )}
      </div>
    </div>
  );
}

export function Qty({
  label,
  value,
  set
}) {
  return (
    <div className="qty">
      <span>{label}</span>

      <div>
        <button
          onClick={() =>
            set(value - 1)
          }
        >
          <Minus size={14} />
        </button>

        <b>{value}</b>

        <button
          onClick={() =>
            set(value + 1)
          }
        >
          <Plus size={14} />
        </button>
      </div>
    </div>
  );
}

/* =========================
   PAY FOR AN EXISTING (PENDING) BOOKING
   Reuses the same /api/payments contract as the initial booking flow,
   just re-entered from "My bookings" instead of from a fresh Booking
   creation, so a traveller can come back and finish a payment they
   started earlier.
========================= */

export function PayBookingModal({ booking, close, done }) {
  const [method, setMethod] = useState('UPI');
  const [paying, setPaying] = useState(false);
  const [err, setErr] = useState('');

  const pay = async () => {
    setPaying(true);
    setErr('');

    try {
      await api('/api/payments', {
        method: 'POST',
        body: JSON.stringify({
          bookingId: booking.bookingId,
          paymentMethod: method,
          totalAmount: booking.totalAmount
        })
      });

      done();
    } catch (error) {
      setErr(error.message);
    } finally {
      setPaying(false);
    }
  };

  return (
    <Modal>
      <div className="modaltop">
        <div>
          <p className="eyebrow">COMPLETE PAYMENT</p>
          <h2>Booking #{String(booking.bookingId).slice(0, 8)}</h2>
        </div>

        <button className="iconbtn" onClick={close} type="button">
          <X />
        </button>
      </div>

      <p className="muted">
        Submit payment for admin verification. The booking becomes
        BOOKED only after the admin confirms that the payment was
        received.
      </p>

      <div className="summary">
        <div>
          <span>Visit</span>
          <b>{dateLabel(booking.visitDate)}</b>
        </div>

        <div>
          <span>Tickets</span>
          <b>
            {booking.numberOfAdults +
              booking.numberOfChildren +
              booking.numberOfSeniorCitizens}
          </b>
        </div>

        <div>
          <span>Total</span>
          <b>{money(booking.totalAmount)}</b>
        </div>
      </div>

      <h3>Payment method</h3>

      <div className="payoptions">
        <button
          type="button"
          className={method === 'UPI' ? 'payoption active' : 'payoption'}
          onClick={() => setMethod('UPI')}
        >
          <WalletCards />
          UPI
        </button>

        <button
          type="button"
          className={method === 'CARD' ? 'payoption active' : 'payoption'}
          onClick={() => setMethod('CARD')}
        >
          <CreditCard />
          Card
        </button>
      </div>

      {err && <div className="error">{err}</div>}

      <button
        type="button"
        className="primary full"
        onClick={pay}
        disabled={paying}
      >
        {paying ? 'Submitting…' : "I've paid — submit for verification"}
      </button>
    </Modal>
  );
}

/* =========================
   BOOKING DETAILS POPUP
   Read-only summary shown from "View details" on any booking card --
   slot date/time, the adult/child/senior split, total paid, and the
   current status, all in one place instead of scattered across the
   card and the countdown line.
========================= */

export function BookingDetailsModal({ booking, slotTime, close }) {
  const totalTickets =
    booking.numberOfAdults +
    booking.numberOfChildren +
    booking.numberOfSeniorCitizens;

  return (
    <Modal>
      <div className="modaltop">
        <div>
          <p className="eyebrow">BOOKING DETAILS</p>
          <h2>Booking #{String(booking.bookingId).slice(0, 8)}</h2>
        </div>

        <button className="iconbtn" onClick={close} type="button">
          <X />
        </button>
      </div>

      <code
        className="fullid"
        title="Click to select, then copy"
        onClick={event =>
          window.getSelection().selectAllChildren(event.target)
        }
      >
        {booking.bookingId}
      </code>

      <div className="summary" style={{ marginTop: 16 }}>
        <div>
          <span>Status</span>
          <b>
            <span
              className={`status ${booking.bookingStatus.toLowerCase()}`}
            >
              {booking.bookingStatus === 'CONFIRMED'
                ? 'BOOKED'
                : booking.bookingStatus}
            </span>
          </b>
        </div>

        <div>
          <span>Visit date</span>
          <b>{dateLabel(booking.visitDate)}</b>
        </div>

        <div>
          <span>Slot time</span>
          <b>{slotTime || 'Not available'}</b>
        </div>

        <div>
          <span>Adult tickets</span>
          <b>{booking.numberOfAdults}</b>
        </div>

        <div>
          <span>Child tickets</span>
          <b>{booking.numberOfChildren}</b>
        </div>

        <div>
          <span>Senior citizen tickets</span>
          <b>{booking.numberOfSeniorCitizens}</b>
        </div>

        <div>
          <span>Total tickets</span>
          <b>{totalTickets}</b>
        </div>

        <div>
          <span>Total amount</span>
          <b>{money(booking.totalAmount)}</b>
        </div>
      </div>

      {booking.bookingStatus === 'PENDING' &&
        booking.paymentExpiresAt && (
          <p className="muted" style={{ marginTop: 14 }}>
            Payment must be verified by an admin before{' '}
            {new Date(
              booking.paymentExpiresAt
            ).toLocaleTimeString('en-IN', {
              hour: 'numeric',
              minute: '2-digit'
            })}
            , or the booking will automatically fail.
          </p>
        )}

      {booking.bookingStatus === 'FAILED' && (
        <p className="muted" style={{ marginTop: 14 }}>
          Payment was not verified in time and this booking failed.
        </p>
      )}

      {booking.bookingStatus === 'CANCELLED' && (
        <p className="muted" style={{ marginTop: 14 }}>
          This booking was cancelled.
        </p>
      )}
    </Modal>
  );
}

/* =========================
   BOOKINGS
========================= */
