import React, { useEffect, useState } from 'react';
import { CheckCircle2, RefreshCw, Ticket } from 'lucide-react';
import { api } from '../api';
import { money, dateLabel, timeLabel } from '../utils';

export function Waitlist() {
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [placesById, setPlacesById] = useState({});

  const load = async () => {
    try {
      setLoading(true);
      setError('');
      const [data, placesData] = await Promise.all([
        api('/waitlist/me'),
        api('/api/places')
      ]);
      setEntries(Array.isArray(data) ? data : []);
      setPlacesById(
        Object.fromEntries(
          (Array.isArray(placesData) ? placesData : []).map(place => [String(place.placeId), place])
        )
      );
    } catch (e) {
      setError(e.message || 'Unable to load waitlist');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const statusClass = status => {
    const value = String(status || '').toUpperCase();
    if (value === 'FULFILLED') return 'status confirmed';
    if (value === 'PARTIALLY_FULFILLED') return 'status pending';
    if (value === 'NOT_FULFILLED' || value === 'REJECTED' || value === 'CANCELLED') return 'status cancelled';
    return 'status pending';
  };

  return (
    <section className="section">
      <div className="sectionhead">
        <div>
          <p className="eyebrow">TRAVELLER</p>
          <h2>My waitlist</h2>
          <p>Track your paid waitlist reservations and final ticket allocation.</p>
        </div>
        <button className="secondary refreshbtn" onClick={load} disabled={loading}>
          <RefreshCw size={16} /> {loading ? 'Refreshing…' : 'Refresh'}
        </button>
      </div>

      {error && <div className="error">{error}</div>}

      {!loading && !error && entries.length === 0 && (
        <div className="empty waitlistempty">
          <Ticket size={34} />
          <h3>No waitlist entries</h3>
          <p>You are not currently waiting for any slot.</p>
        </div>
      )}

      <div className="waitlistcards">
        {entries.map(entry => (
          <article className="waitlistcard" key={entry.id}>
            <div className="waitlistcardtop">
              <div>
                <p className="eyebrow">WAITLIST ENTRY</p>
                <h3>{placesById[String(entry.placeId)]?.name || 'Place'}</h3>
                <p className="muted">
                  {entry.slotStartTime ? dateLabel(entry.slotStartTime.slice(0, 10)) : '-'}
                  {' • '}
                  {entry.slotStartTime ? timeLabel(entry.slotStartTime) : '-'}
                  {entry.slotEndTime ? ` - ${timeLabel(entry.slotEndTime)}` : ''}
                </p>
              </div>
              <span className={statusClass(entry.status)}>
                {String(entry.status || 'WAITING').replaceAll('_', ' ')}
              </span>
            </div>

            <div className="waitlistgrid">
              <div><span>Requested</span><strong>{entry.requestedQuantity}</strong></div>
              <div><span>Allocated</span><strong>{entry.allocatedQuantity ?? 0}</strong></div>
              <div><span>Price / reservation</span><strong>{money(entry.pricePerReservation || 0)}</strong></div>
              <div><span>Paid</span><strong>{money(entry.amountPaid || 0)}</strong></div>
              <div><span>Final amount</span><strong>{money(entry.finalAmount || 0)}</strong></div>
              <div><span>Refund</span><strong>{money(entry.refundAmount || 0)}</strong></div>
            </div>

            <div className="waitlistmeta">
              <span>{entry.allowPartial ? 'Partial allotment allowed' : 'Complete allotment required'}</span>
              {entry.bookingId && <span>Booking: {String(entry.bookingId).slice(0, 8)}</span>}
              {entry.paymentId && <span>Payment: {String(entry.paymentId).slice(0, 8)}</span>}
            </div>

            {entry.bookingId && String(entry.status).toUpperCase() === 'FULFILLED' && (
              <div className="waitlistbookingnotice" role="status">
                <CheckCircle2 />

                <div>
                  <strong>Tickets confirmed!</strong>

                  <span>
                    Your confirmed tickets are now available in <b>My Bookings</b>.
                  </span>
                </div>
              </div>
            )}
          </article>
        ))}
      </div>
    </section>
  );
}
