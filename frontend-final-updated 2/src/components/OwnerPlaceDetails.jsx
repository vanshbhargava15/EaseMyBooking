import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { money, dateLabel, timeLabel } from '../utils';
import { Loading, Empty } from './Common';
import { Field } from './Auth';

export function OwnerPlaceDetails({
  place,
  close
}) {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState('');
  const [refreshing, setRefreshing] = useState(false);

  const load = async (showRefresh = false) => {
    try {
      if (showRefresh) {
        setRefreshing(true);
      } else {
        setLoading(true);
      }

      setErr('');

      const data = await api(
        `/api/bookings/owner/place/${place.placeId}`
      );

      setBookings(Array.isArray(data) ? data : []);
    } catch (error) {
      setErr(error.message);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    load();
  }, [place.placeId]);

  const confirmedBookings = useMemo(
    () =>
      bookings.filter(
        booking =>
          booking.bookingStatus === 'CONFIRMED'
      ),
    [bookings]
  );

  const revenue = useMemo(() => {
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const startOfWeek = new Date(today);
    const day = startOfWeek.getDay();
    const mondayOffset = day === 0 ? 6 : day - 1;
    startOfWeek.setDate(
      startOfWeek.getDate() - mondayOffset
    );

    const startOfMonth = new Date(
      today.getFullYear(),
      today.getMonth(),
      1
    );

    const amountFor = predicate =>
      confirmedBookings
        .filter(booking =>
          predicate(
            new Date(`${booking.visitDate}T00:00:00`)
          )
        )
        .reduce(
          (sum, booking) =>
            sum + Number(booking.totalAmount || 0),
          0
        );

    return {
      daily: amountFor(
        date => date.getTime() === today.getTime()
      ),
      weekly: amountFor(
        date => date >= startOfWeek && date <= today
      ),
      monthly: amountFor(
        date => date >= startOfMonth && date <= today
      )
    };
  }, [confirmedBookings]);

  const dailyTrend = useMemo(() => {
    const result = [];
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    for (let i = 6; i >= 0; i -= 1) {
      const date = new Date(today);
      date.setDate(date.getDate() - i);

      const key = date.toISOString().slice(0, 10);
      const dayBookings =
        confirmedBookings.filter(
          booking => booking.visitDate === key
        );

      result.push({
        key,
        label: date.toLocaleDateString(
          'en-IN',
          {
            weekday: 'short',
            day: 'numeric'
          }
        ),
        bookings: dayBookings.length,
        revenue: dayBookings.reduce(
          (sum, booking) =>
            sum + Number(booking.totalAmount || 0),
          0
        )
      });
    }

    return result;
  }, [confirmedBookings]);

  const maxDailyRevenue = Math.max(
    ...dailyTrend.map(day => day.revenue),
    1
  );

  const [filterDate, setFilterDate] = useState('');
  const [filterSlotId, setFilterSlotId] = useState('');

  const slotGroups = useMemo(() => {
    const groups = new Map();

    bookings.forEach(booking => {
      const key = booking.slotId;

      if (!groups.has(key)) {
        groups.set(key, {
          slotId: key,
          startTime: booking.slotStartTime,
          endTime: booking.slotEndTime,
          bookings: [],
          confirmedRevenue: 0
        });
      }

      const group = groups.get(key);
      group.bookings.push(booking);

      if (
        booking.bookingStatus === 'CONFIRMED'
      ) {
        group.confirmedRevenue += Number(
          booking.totalAmount || 0
        );
      }
    });

    return Array.from(groups.values()).sort(
      (a, b) =>
        new Date(a.startTime || 0).getTime() -
        new Date(b.startTime || 0).getTime()
    );
  }, [bookings]);

  const availableDates = useMemo(() => {
    const dates = new Set();

    slotGroups.forEach(group => {
      if (group.startTime) {
        dates.add(group.startTime.slice(0, 10));
      }
    });

    return Array.from(dates).sort();
  }, [slotGroups]);

  const slotOptionsForDate = useMemo(() => {
    return slotGroups.filter(
      group =>
        !filterDate ||
        group.startTime?.slice(0, 10) === filterDate
    );
  }, [slotGroups, filterDate]);

  const filteredSlotGroups = useMemo(() => {
    return slotGroups.filter(group => {
      const matchesDate =
        !filterDate ||
        group.startTime?.slice(0, 10) === filterDate;

      const matchesSlot =
        !filterSlotId || group.slotId === filterSlotId;

      return matchesDate && matchesSlot;
    });
  }, [slotGroups, filterDate, filterSlotId]);

  const hasActiveFilters = Boolean(
    filterDate || filterSlotId
  );

  const totalTickets = booking =>
    Number(booking.numberOfAdults || 0) +
    Number(booking.numberOfChildren || 0) +
    Number(booking.numberOfSeniorCitizens || 0);

  return (
    <div className="backdrop">
      <div
        className="formmodal"
        style={{
          width: 'min(1180px, 96vw)',
          maxHeight: '92vh',
          overflowY: 'auto'
        }}
      >
        <div className="modaltop">
          <div>
            <p className="eyebrow">
              PLACE ANALYTICS
            </p>
            <h2>{place.name}</h2>
            <p
              className="muted"
              style={{ marginTop: 5 }}
            >
              {place.category} · {place.city}
            </p>
          </div>

          <div
            style={{
              display: 'flex',
              gap: 8
            }}
          >
            <button
              className="secondary"
              type="button"
              disabled={
                loading || refreshing
              }
              onClick={() => load(true)}
            >
              <BarChart3 size={16} />
              {refreshing
                ? 'Refreshing…'
                : 'Refresh'}
            </button>

            <button
              className="iconbtn"
              onClick={close}
              type="button"
            >
              <X />
            </button>
          </div>
        </div>

        {loading ? (
          <Loading />
        ) : (
          <>
            {err && (
              <div className="error">
                {err}
              </div>
            )}

            <div
              style={{
                display: 'grid',
                gridTemplateColumns:
                  'repeat(4, minmax(0, 1fr))',
                gap: 12,
                marginBottom: 22
              }}
            >
              <div className="stat">
                <div className="staticon">
                  <IndianRupee />
                </div>
                <span>Today's revenue</span>
                <b>{money(revenue.daily)}</b>
              </div>

              <div className="stat">
                <div className="staticon">
                  <CalendarDays />
                </div>
                <span>This week's revenue</span>
                <b>{money(revenue.weekly)}</b>
              </div>

              <div className="stat">
                <div className="staticon">
                  <BarChart3 />
                </div>
                <span>This month's revenue</span>
                <b>{money(revenue.monthly)}</b>
              </div>

              <div className="stat">
                <div className="staticon">
                  <Ticket />
                </div>
                <span>Confirmed bookings</span>
                <b>{confirmedBookings.length}</b>
              </div>
            </div>

            <div
              style={{
                display: 'grid',
                gridTemplateColumns:
                  'minmax(0, 1.15fr) minmax(280px, .85fr)',
                gap: 16,
                marginBottom: 24
              }}
            >
              <div
                style={{
                  border: '1px solid #e8e8e8',
                  borderRadius: 16,
                  padding: 18,
                  background: '#fff'
                }}
              >
                <div
                  style={{
                    display: 'flex',
                    justifyContent:
                      'space-between',
                    alignItems: 'center',
                    gap: 12,
                    marginBottom: 16
                  }}
                >
                  <div>
                    <p className="eyebrow">
                      LAST 7 DAYS
                    </p>
                    <h3>
                      Revenue & bookings
                    </h3>
                  </div>

                  <span className="muted">
                    Confirmed only
                  </span>
                </div>

                {dailyTrend.map(day => (
                  <div
                    key={day.key}
                    style={{
                      display: 'grid',
                      gridTemplateColumns:
                        '70px 1fr 105px',
                      gap: 10,
                      alignItems: 'center',
                      marginBottom: 12
                    }}
                  >
                    <small>
                      {day.label}
                    </small>

                    <div
                      style={{
                        height: 8,
                        borderRadius: 999,
                        background: '#eee',
                        overflow: 'hidden'
                      }}
                    >
                      <div
                        style={{
                          width: `${
                            day.revenue
                              ? Math.max(
                                  5,
                                  (day.revenue /
                                    maxDailyRevenue) *
                                    100
                                )
                              : 0
                          }%`,
                          height: '100%',
                          background:
                            'var(--accent, #111)',
                          borderRadius: 999
                        }}
                      />
                    </div>

                    <div
                      style={{
                        textAlign: 'right'
                      }}
                    >
                      <b>
                        {money(day.revenue)}
                      </b>
                      <small
                        className="muted"
                        style={{
                          display: 'block'
                        }}
                      >
                        {day.bookings} bookings
                      </small>
                    </div>
                  </div>
                ))}
              </div>

              <div
                style={{
                  border: '1px solid #e8e8e8',
                  borderRadius: 16,
                  padding: 18,
                  background: '#fff'
                }}
              >
                <p className="eyebrow">
                  PLACE DETAILS
                </p>

                <h3>
                  {place.name}
                </h3>

                <div
                  style={{
                    display: 'grid',
                    gap: 11,
                    marginTop: 15
                  }}
                >
                  <div>
                    <small className="muted">
                      Location
                    </small>
                    <div
                      style={{
                        display: 'flex',
                        gap: 6,
                        marginTop: 3
                      }}
                    >
                      <MapPin size={15} />
                      <b>
                        {place.address ||
                          place.city ||
                          'Not provided'}
                      </b>
                    </div>
                  </div>

                  <div>
                    <small className="muted">
                      Ticket pricing
                    </small>

                    <div
                      style={{
                        display: 'grid',
                        gridTemplateColumns:
                          'repeat(3, 1fr)',
                        gap: 8,
                        marginTop: 7
                      }}
                    >
                      <span>
                        Adult
                        <b
                          style={{
                            display: 'block'
                          }}
                        >
                          {money(
                            place.adultTicketPrice
                          )}
                        </b>
                      </span>

                      <span>
                        Child
                        <b
                          style={{
                            display: 'block'
                          }}
                        >
                          {money(
                            place.childTicketPrice ??
                              place.adultTicketPrice
                          )}
                        </b>
                      </span>

                      <span>
                        Senior
                        <b
                          style={{
                            display: 'block'
                          }}
                        >
                          {money(
                            place.seniorTicketPrice ??
                              place.adultTicketPrice
                          )}
                        </b>
                      </span>
                    </div>
                  </div>

                  <div>
                    <small className="muted">
                      Total bookings loaded
                    </small>
                    <b
                      style={{
                        display: 'block',
                        marginTop: 3
                      }}
                    >
                      {bookings.length}
                    </b>
                  </div>
                </div>
              </div>
            </div>

            <div>
              <div
                className="sectionhead"
                style={{ marginTop: 0 }}
              >
                <div>
                  <p className="eyebrow">
                    SLOT-WISE BOOKINGS
                  </p>

                  <h2>
                    Bookings by time slot
                  </h2>
                </div>

                <span>
                  {filteredSlotGroups.length} of{' '}
                  {slotGroups.length} slots
                </span>
              </div>

              <div
                style={{
                  display: 'flex',
                  gap: 10,
                  alignItems: 'flex-end',
                  flexWrap: 'wrap',
                  marginBottom: 18
                }}
              >
                <Field label="Filter by date">
                  <select
                    value={filterDate}
                    onChange={event => {
                      setFilterDate(event.target.value);
                      setFilterSlotId('');
                    }}
                  >
                    <option value="">
                      All dates
                    </option>

                    {availableDates.map(d => (
                      <option key={d} value={d}>
                        {dateLabel(d)}
                      </option>
                    ))}
                  </select>
                </Field>

                <Field label="Filter by slot time">
                  <select
                    value={filterSlotId}
                    onChange={event =>
                      setFilterSlotId(event.target.value)
                    }
                  >
                    <option value="">
                      All slots
                    </option>

                    {slotOptionsForDate.map(group => (
                      <option
                        key={group.slotId}
                        value={group.slotId}
                      >
                        {group.startTime && group.endTime
                          ? `${timeLabel(group.startTime)} - ${timeLabel(group.endTime)}`
                          : 'Time unavailable'}
                      </option>
                    ))}
                  </select>
                </Field>

                {hasActiveFilters && (
                  <button
                    type="button"
                    className="secondary"
                    onClick={() => {
                      setFilterDate('');
                      setFilterSlotId('');
                    }}
                  >
                    Clear filters
                  </button>
                )}
              </div>

              {!filteredSlotGroups.length ? (
                <Empty
                  title={
                    hasActiveFilters
                      ? 'No bookings match this filter'
                      : 'No bookings for this place'
                  }
                  text={
                    hasActiveFilters
                      ? 'Try a different date or slot, or clear the filters.'
                      : 'Bookings will appear here after travellers make reservations.'
                  }
                />
              ) : (
                <div
                  style={{
                    display: 'grid',
                    gap: 14
                  }}
                >
                  {filteredSlotGroups.map(group => (
                    <div
                      key={group.slotId}
                      style={{
                        border:
                          '1px solid #e5e5e5',
                        borderRadius: 16,
                        padding: 16,
                        background: '#fafafa'
                      }}
                    >
                      <div
                        style={{
                          display: 'flex',
                          justifyContent:
                            'space-between',
                          alignItems: 'center',
                          gap: 12,
                          marginBottom: 13,
                          flexWrap: 'wrap'
                        }}
                      >
                        <div>
                          <div
                            style={{
                              display: 'flex',
                              alignItems:
                                'center',
                              gap: 7
                            }}
                          >
                            <Clock3
                              size={17}
                            />
                            <h3>
                              {group.startTime &&
                              group.endTime
                                ? `${dateLabel(
                                    group.startTime.slice(0, 10)
                                  )} · ${timeLabel(
                                    group.startTime
                                  )} - ${timeLabel(
                                    group.endTime
                                  )}`
                                : 'Slot time unavailable'}
                            </h3>
                          </div>

                          <small className="muted">
                            Slot ID: {group.slotId}
                          </small>
                        </div>

                        <div
                          style={{
                            display: 'flex',
                            gap: 14,
                            alignItems:
                              'center'
                          }}
                        >
                          <span>
                            <small
                              className="muted"
                              style={{
                                display: 'block'
                              }}
                            >
                              Bookings
                            </small>
                            <b>
                              {group.bookings.length}
                            </b>
                          </span>

                          <span>
                            <small
                              className="muted"
                              style={{
                                display: 'block'
                              }}
                            >
                              Revenue
                            </small>
                            <b>
                              {money(
                                group.confirmedRevenue
                              )}
                            </b>
                          </span>
                        </div>
                      </div>

                      <div
                        style={{
                          display: 'grid',
                          gap: 8
                        }}
                      >
                        {group.bookings.map(
                          booking => (
                            <div
                              key={
                                booking.bookingId
                              }
                              style={{
                                border:
                                  '1px solid #e7e7e7',
                                borderRadius: 12,
                                padding: 12,
                                display: 'grid',
                                gridTemplateColumns:
                                  'minmax(180px, 1.5fr) repeat(3, minmax(90px, 1fr))',
                                gap: 12,
                                alignItems:
                                  'center',
                                background:
                                  '#fff'
                              }}
                            >
                              <div>
                                <b>
                                  #
                                  {String(
                                    booking.bookingId ||
                                      ''
                                  ).slice(
                                    0,
                                    8
                                  )}
                                </b>

                                <div
                                  className="muted"
                                  style={{
                                    marginTop: 3
                                  }}
                                >
                                  {booking.visitDate
                                    ? dateLabel(
                                        booking.visitDate
                                      )
                                    : 'Date unavailable'}
                                </div>
                              </div>

                              <div>
                                <small className="muted">
                                  Guests
                                </small>

                                <div>
                                  <b>
                                    {totalTickets(
                                      booking
                                    )}
                                  </b>
                                </div>
                              </div>

                              <div>
                                <small className="muted">
                                  Revenue
                                </small>

                                <div>
                                  <b>
                                    {money(
                                      booking.totalAmount
                                    )}
                                  </b>
                                </div>
                              </div>

                              <span
                                className={`status ${String(
                                  booking.bookingStatus ||
                                    'UNKNOWN'
                                ).toLowerCase()}`}
                              >
                                {booking.bookingStatus ===
                                'CONFIRMED'
                                  ? 'BOOKED'
                                  : booking.bookingStatus}
                              </span>
                            </div>
                          )
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </>
        )}
      </div>
    </div>
  );
}

