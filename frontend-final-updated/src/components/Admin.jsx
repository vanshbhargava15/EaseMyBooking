import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { money, resolveImageUrl } from '../utils';
import { Loading, Empty } from './Common';
import { Stat } from './Owner';

export function Admin() {
  const [
    places,
    setPlaces
  ] = useState([]);

  const [
    loading,
    setLoading
  ] = useState(true);

  const [
    err,
    setErr
  ] = useState('');

  const [
    busy,
    setBusy
  ] = useState('');

  const load = () => {
    setLoading(true);
    setErr('');

    api('/api/places/admin')
      .then(setPlaces)
      .catch(error =>
        setErr(error.message)
      )
      .finally(() =>
        setLoading(false)
      );
  };

  useEffect(
    load,
    []
  );

  const change =
    async (
      id,
      status
    ) => {
      setBusy(id);

      try {
        await api(
          `/api/places/${id}/status?status=${status}`,
          {
            method: 'PATCH'
          }
        );

        await load();
      } catch (error) {
        setErr(error.message);
      } finally {
        setBusy('');
      }
    };

  const pending =
    places.filter(
      place =>
        place.status ===
        'PENDING'
    );

  const approved =
    places.filter(
      place =>
        place.status ===
        'APPROVED'
    );

  const held =
    places.filter(
      place =>
        place.status === 'HOLD'
    );

  const rejected =
    places.filter(
      place =>
        place.status ===
        'REJECTED'
    );

  const card = (
    place,
    actions
  ) => (
    <article
      className="approval"
      key={place.placeId}
    >
      <div className="approvalimg">
        {place.photoUrls?.[0] ? (
          <img
            src={
              resolveImageUrl(place.photoUrls[0])
            }
            alt=""
          />
        ) : (
          <Building2 />
        )}
      </div>

      <div className="approvalbody">
        <div className="titleline">
          <h3>
            {place.name}
          </h3>

          <span
            className={`status ${place.status.toLowerCase()}`}
          >
            {place.status}
          </span>
        </div>

        <p>
          {place.category} ·{' '}
          {place.city} · Owner #
          {place.ownerId}
        </p>

        <p>
          {place.address}
        </p>

        <p className="muted">
          {place.description ||
            'No description provided.'}
        </p>

        <div className="prices">
          Adult{' '}
          {money(
            place.adultTicketPrice
          )}{' '}
          · Child{' '}
          {money(
            place.childTicketPrice ??
              place.adultTicketPrice
          )}{' '}
          · Senior{' '}
          {money(
            place.seniorTicketPrice ??
              place.adultTicketPrice
          )}
        </div>
      </div>

      <div className="approvalactions">
        {actions(place)}
      </div>
    </article>
  );

  return (
    <>
      <section className="dashhead">
        <div>
          <p className="eyebrow">
            ADMIN CONSOLE
          </p>

          <h1>
            Place management
          </h1>

          <p>
            Approve owner submissions and
            control which places are
            currently available to
            travellers.
          </p>
        </div>

        <div className="admincount">
          <ShieldCheck size={18} />

          <b>
            {pending.length}
          </b>

          <span>
            pending
          </span>
        </div>
      </section>

      <div className="stats">
        <Stat
          label="All places"
          value={places.length}
          icon={<Building2 />}
        />

        <Stat
          label="Pending"
          value={pending.length}
          icon={<Clock3 />}
        />

        <Stat
          label="Approved"
          value={approved.length}
          icon={<CircleCheck />}
        />

        <Stat
          label="On hold"
          value={held.length}
          icon={<CircleX />}
        />
      </div>

      {err && (
        <div className="error">
          {err}
        </div>
      )}

      {loading ? (
        <Loading />
      ) : (
        <>
          {pending.length > 0 && (
            <>
              <div className="sectionhead">
                <div>
                  <p className="eyebrow">
                    REVIEW
                  </p>

                  <h2>
                    Pending approvals
                  </h2>
                </div>

                <span>
                  {pending.length} waiting
                </span>
              </div>

              <div className="approvals">
                {pending.map(
                  place =>
                    card(
                      place,
                      () => (
                        <>
                          <button
                            className="approve"
                            disabled={
                              busy ===
                              place.placeId
                            }
                            onClick={() =>
                              change(
                                place.placeId,
                                'APPROVED'
                              )
                            }
                          >
                            <Check size={17} />
                            Approve
                          </button>

                          <button
                            className="reject"
                            disabled={
                              busy ===
                              place.placeId
                            }
                            onClick={() =>
                              change(
                                place.placeId,
                                'REJECTED'
                              )
                            }
                          >
                            <X size={17} />
                            Reject
                          </button>
                        </>
                      )
                    )
                )}
              </div>
            </>
          )}

          {(approved.length > 0 ||
            held.length > 0) && (
            <>
              <div
                className="sectionhead"
                style={{
                  marginTop: 32
                }}
              >
                <div>
                  <p className="eyebrow">
                    ACTIVE CONTROL
                  </p>

                  <h2>
                    Listed places
                  </h2>
                </div>

                <span>
                  {approved.length} active
                  {' · '}
                  {held.length} held
                </span>
              </div>

              <div className="approvals">
                {[...approved, ...held].map(
                  place =>
                    card(
                      place,
                      () =>
                        place.status ===
                        'APPROVED' ? (
                          <button
                            className="reject"
                            disabled={
                              busy ===
                              place.placeId
                            }
                            onClick={() =>
                              change(
                                place.placeId,
                                'HOLD'
                              )
                            }
                          >
                            <Clock3 size={17} />
                            Put on hold
                          </button>
                        ) : (
                          <button
                            className="approve"
                            disabled={
                              busy ===
                              place.placeId
                            }
                            onClick={() =>
                              change(
                                place.placeId,
                                'APPROVED'
                              )
                            }
                          >
                            <CircleCheck
                              size={17}
                            />
                            Release hold
                          </button>
                        )
                    )
                )}
              </div>
            </>
          )}

          {rejected.length > 0 && (
            <>
              <div
                className="sectionhead"
                style={{
                  marginTop: 32
                }}
              >
                <div>
                  <p className="eyebrow">
                    DECISIONS
                  </p>

                  <h2>
                    Rejected submissions
                  </h2>
                </div>

                <span>
                  {rejected.length} rejected
                </span>
              </div>

              <div className="approvals">
                {rejected.map(
                  place =>
                    card(
                      place,
                      () => (
                        <button
                          className="approve"
                          disabled={
                            busy ===
                            place.placeId
                          }
                          onClick={() =>
                            change(
                              place.placeId,
                              'APPROVED'
                            )
                          }
                        >
                          <Check size={17} />
                          Approve now
                        </button>
                      )
                    )
                )}
              </div>
            </>
          )}

          {!pending.length &&
            !approved.length &&
            !held.length &&
            !rejected.length && (
              <Empty
                title="No places found"
                text="Owner submissions will appear here."
              />
            )}
        </>
      )}
    </>
  );
}

/* =========================
   PROFILE
========================= */
