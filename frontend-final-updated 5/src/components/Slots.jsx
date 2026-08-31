import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, Info, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { timeLabel } from '../utils';
import { Modal } from './Common';
import { Field } from './Auth';

function InfoTip({ text, ariaLabel }) {
  return (
    <span className="field-info">
      <button
        type="button"
        className="info-icon"
        aria-label={ariaLabel || 'More information'}
      >
        <Info size={13} />
      </button>

      <span className="info-tooltip">
        {text}
      </span>
    </span>
  );
}
export function Slots({
  place,
  close
}) {
  const [date, setDate] = useState(
    new Date(Date.now() + 86400000).toISOString().slice(0, 10)
  );
  const [slots, setSlots] = useState([]);
  const [editingSlot, setEditingSlot] = useState(null);
  const [f, setF] = useState({
    start: '10:00',
    end: '12:00',
    capacity: 60,
    cutoff: '',
    waitlistPrice: ''
  });
  const [err, setErr] = useState('');
  const [loading, setLoading] = useState(false);

  const load = async () => {
    try {
      setErr('');
      const data = await api(`/places/${place.placeId}/slots?date=${date}`);
      setSlots(data || []);
    } catch (error) {
      setErr(error.message);
      setSlots([]);
    }
  };

  // IMPORTANT: do not pass load directly to useEffect because it returns a Promise.
  // Returning that Promise makes React fail when the date changes or the modal closes.
  useEffect(() => {
    load();
  }, [date, place.placeId]);

  const add = async event => {
    event.preventDefault();
    setLoading(true);
    setErr('');

    if (f.start >= f.end) {
      setErr('End time must be after start time.');
      setLoading(false);
      return;
    }

    if (f.cutoff && (!f.waitlistPrice || Number(f.waitlistPrice) < 0)) {
      setErr('Enter a valid waitlist price per reservation.');
      setLoading(false);
      return;
    }

    if (f.cutoff && f.cutoff >= f.start) {
      setErr('Waitlist cutoff must be before the slot start time.');
      setLoading(false);
      return;
    }

    try {
      await api(`/places/${place.placeId}/slots`, {
        method: 'POST',
        body: JSON.stringify({
          startTime: `${date}T${f.start}:00`,
          endTime: `${date}T${f.end}:00`,
          totalCapacity: Number(f.capacity),
          waitlistCutoffAt: f.cutoff ? `${date}T${f.cutoff}:00` : null,
          waitlistPricePerReservation: f.cutoff ? Number(f.waitlistPrice) : null
        })
      });
      await load();
    } catch (error) {
      setErr(error.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <Modal>
        <div className="modaltop">
          <div>
            <p className="eyebrow">SLOT MANAGEMENT</p>
            <h2>{place.name}</h2>
          </div>
          <button className="iconbtn" onClick={close} type="button"><X /></button>
        </div>

        <Field label="Date">
          <input
            type="date"
            value={date}
            onChange={event => setDate(event.target.value)}
          />
        </Field>

        <div className="slotlayout">
          <div>
            <h3>Existing slots</h3>
            {slots.length ? (
              <div className="slotlist">
                {slots.map(slot => (
                  <div className="slotrow" key={slot.id}>
                    <span>
                      {timeLabel(slot.startTime)} - {timeLabel(slot.endTime)}
                    </span>
                    <b>
                      {slot.bookedCount}/{slot.totalCapacity}
                      <span className="slotwaitlistcount">
                        {' '}· Waitlist: {slot.waitlistAvailableCount || 0}
                      </span>
                    </b>
                    <span>{slot.status}</span>
                    <button
                      type="button"
                      className="secondary"
                      onClick={() => setEditingSlot(slot)}
                    >
                      Update
                    </button>
                  </div>
                ))}
              </div>
            ) : (
              <p className="muted">No slots on this date.</p>
            )}
          </div>

          <form onSubmit={add}>
            <h3>Add slot</h3>
            <Field label="Start">
              <input type="time" value={f.start}
                onChange={event => setF({...f, start: event.target.value})} />
            </Field>
            <Field label="End">
              <input type="time" value={f.end}
                onChange={event => setF({...f, end: event.target.value})} />
            </Field>
            <Field label="Capacity">
              <input type="number" min="1" value={f.capacity}
                onChange={event => setF({...f, capacity: event.target.value})} />
            </Field>
            <Field
              label={
                <span className="field-label-with-info">
                  Waitlist cutoff
                  <InfoTip
                    ariaLabel="Information about waitlist cutoff"
                    text="The cutoff time is the deadline for travellers to join the waitlist for this slot after the slot is booked at maximum capacity. After the cutoff, no new waitlist entries are accepted."
                  />
                </span>
              }
            >
              <input
                type="time"
                value={f.cutoff}
                onChange={event => setF({...f, cutoff: event.target.value})}
              />
            </Field>
{/*             <Field label="Waitlist cutoff"> */}
{/*               <input type="time" value={f.cutoff} */}
{/*                 onChange={event => setF({...f, cutoff: event.target.value})} /> */}
{/*             </Field> */}
<Field
  label={
    <span className="field-label-with-info">
      Waitlist price per reservation
      <InfoTip
        ariaLabel="Information about waitlist price"
        text="Advice: keep the waitlist price higher than the usual ticket price to account for priority waitlist allocation. Use one common price per reservation; do not set separate Adult, Child, or Senior Citizen prices."
      />
    </span>
  }
>
  <input
    type="number"
    min="0"
    step="0.01"
    value={f.waitlistPrice}
    disabled={!f.cutoff}
    placeholder="₹ per reservation"
    onChange={event => setF({...f, waitlistPrice: event.target.value})}
  />
</Field>
{/*             <Field label="Waitlist price per reservation"> */}
{/*               <input */}
{/*                 type="number" */}
{/*                 min="0" */}
{/*                 step="0.01" */}
{/*                 value={f.waitlistPrice} */}
{/*                 disabled={!f.cutoff} */}
{/*                 placeholder="₹ per reservation" */}
{/*                 onChange={event => setF({...f, waitlistPrice: event.target.value})} */}
{/*               /> */}
{/*             </Field> */}
            {err && <div className="error">{err}</div>}
            <button className="primary full" disabled={loading}>
              {loading ? 'Adding…' : 'Add slot'}
            </button>
          </form>
        </div>
      </Modal>

      {editingSlot && (
        <UpdateSlot
          slot={editingSlot}
          close={() => setEditingSlot(null)}
          done={async () => {
            setEditingSlot(null);
            await load();
          }}
        />
      )}
    </>
  );
}

export function UpdateSlot({ slot, close, done }) {
  const toTime = value => value ? String(value).slice(11, 16) : '';
  const toDate = value => value ? String(value).slice(0, 10) : '';

  const [f, setF] = useState({
    start: toTime(slot.startTime),
    end: toTime(slot.endTime),
    capacity: slot.totalCapacity,
    cutoff: toTime(slot.waitlistCutoffAt),
    waitlistPrice: slot.waitlistPricePerReservation ?? '',
    status: slot.status || 'OPEN'
  });
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState('');

  const minimumCapacity = Number(slot.bookedCount || 0) + Number(slot.heldCount || 0) + Number(slot.waitlistAvailableCount || 0);

  const update = async event => {
    event.preventDefault();
    setErr('');

    if (f.start >= f.end) {
      setErr('End time must be after start time.');
      return;
    }

    if (Number(f.capacity) < minimumCapacity) {
      setErr(`Capacity cannot be below ${minimumCapacity} because those tickets are already booked, held, or reserved for waitlist processing.`);
      return;
    }

    if (f.cutoff && (!f.waitlistPrice || Number(f.waitlistPrice) < 0)) {
      setErr('Enter a valid waitlist price per reservation.');
      return;
    }

    if (f.cutoff && f.cutoff >= f.start) {
      setErr('Waitlist cutoff must be before the slot start time.');
      return;
    }

    setLoading(true);
    try {
      await api(`/slots/${slot.id}`, {
        method: 'PUT',
        body: JSON.stringify({
          startTime: `${toDate(slot.startTime)}T${f.start}:00`,
          endTime: `${toDate(slot.endTime)}T${f.end}:00`,
          totalCapacity: Number(f.capacity),
          waitlistCutoffAt: f.cutoff ? `${toDate(slot.startTime)}T${f.cutoff}:00` : null,
          waitlistPricePerReservation: f.cutoff ? Number(f.waitlistPrice) : null,
          status: f.status
        })
      });
      await done();
    } catch (error) {
      setErr(error.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal>
      <div className="modaltop">
        <div>
          <p className="eyebrow">SLOT MANAGEMENT</p>
          <h2>Update slot</h2>
        </div>
        <button className="iconbtn" onClick={close} type="button"><X /></button>
      </div>

      <p className="muted">
        No admin approval is required. Capacity cannot be reduced below the current booked and held count.
      </p>

      <form onSubmit={update} className="formgrid">
        <Field label="Start time">
          <input type="time" value={f.start}
            onChange={event => setF({...f, start: event.target.value})} />
        </Field>
        <Field label="End time">
          <input type="time" value={f.end}
            onChange={event => setF({...f, end: event.target.value})} />
        </Field>
        <Field label={`Capacity (minimum ${minimumCapacity})`}>
          <input type="number" min={minimumCapacity} value={f.capacity}
            onChange={event => setF({...f, capacity: event.target.value})} />
        </Field>
        <Field label="Waitlist cutoff">
          <input type="time" value={f.cutoff}
            onChange={event => setF({...f, cutoff: event.target.value})} />
        </Field>
        <Field label="Waitlist price per reservation">
          <input
            type="number"
            min="0"
            step="0.01"
            value={f.waitlistPrice}
            disabled={!f.cutoff}
            placeholder="₹ per reservation"
            onChange={event => setF({...f, waitlistPrice: event.target.value})}
          />
        </Field>
        <Field label="Status">
          <select value={f.status}
            onChange={event => setF({...f, status: event.target.value})}>
            <option value="OPEN">OPEN</option>
            <option value="CLOSED">CLOSED</option>
          </select>
        </Field>
        {err && <div className="span2 error">{err}</div>}
        <div className="modalactions span2">
          <button type="button" className="secondary" onClick={close}>Cancel</button>
          <button className="primary" disabled={loading}>
            {loading ? 'Updating…' : 'Update slot'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
