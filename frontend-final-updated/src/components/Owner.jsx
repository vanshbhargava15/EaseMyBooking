import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { money, resolveImageUrl } from '../utils';
import { Loading, Empty } from './Common';
import { OwnerPlaceDetails } from './OwnerPlaceDetails';
import { CreatePlace } from './CreatePlace';
import { EditPlace } from './EditPlace';
import { Slots } from './Slots';

export function Owner({ user }) {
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
    create,
    setCreate
  ] = useState(false);

  const [
    manage,
    setManage
  ] = useState(null);

  const [
    analyticsPlace,
    setAnalyticsPlace
  ] = useState(null);

  const [
    editPlace,
    setEditPlace
  ] = useState(null);

  const load = () => {
    setLoading(true);

    api('/api/places/owner')
      .then(data =>
        setPlaces(data || [])
      )
      .catch(error =>
        setErr(error.message)
      )
      .finally(() =>
        setLoading(false)
      );
  };

  useEffect(
    load,
    [user.userId]
  );

  return (
    <>
      <section className="dashhead">
        <div>
          <p className="eyebrow">
            OWNER DASHBOARD
          </p>

          <h1>
            Manage your places
          </h1>

          <p>
            Submit a place for approval,
            then create live slots after
            approval.
          </p>
        </div>

        <button
          className="primary"
          onClick={() =>
            setCreate(true)
          }
        >
          <Plus size={18} />
          Add new place
        </button>
      </section>

      <div className="stats">
        <Stat
          label="My places"
          value={places.length}
          icon={<Building2 />}
        />

        <Stat
          label="Approved"
          value={
            places.filter(
              place =>
                place.status ===
                'APPROVED'
            ).length
          }
          icon={<CircleCheck />}
        />

        <Stat
          label="Pending"
          value={
            places.filter(
              place =>
                place.status ===
                'PENDING'
            ).length
          }
          icon={<Clock3 />}
        />

        <Stat
          label="Rejected"
          value={
            places.filter(
              place =>
                place.status ===
                'REJECTED'
            ).length
          }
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
        <div className="ownerlist">
          {places.map(place => (
            <OwnerPlace
              key={place.placeId}
              p={place}
              manage={() =>
                setManage(place)
              }
              onEdit={() =>
                setEditPlace(place)
              }
              onViewDetails={() =>
                  setAnalyticsPlace(place)
                }
            />
          ))}
        </div>
      )}

      {!loading &&
        !places.length && (
          <Empty
            title="No places added"
            text="Add your first place and send it for admin approval."
          />
        )}

      {create && (
        <CreatePlace
          close={() =>
            setCreate(false)
          }
          done={() => {
            setCreate(false);
            load();
          }}
        />
      )}
        {editPlace && (
          <EditPlace
            place={editPlace}
            close={() =>
              setEditPlace(null)
            }
            done={() => {
              setEditPlace(null);
              load();
            }}
          />
        )}

      {manage && (
        <Slots
          place={manage}
          close={() =>
            setManage(null)
          }
        />
      )}

      {analyticsPlace && (
        <OwnerPlaceDetails
          place={analyticsPlace}
          close={() => setAnalyticsPlace(null)}
        />
      )}
    </>
  );
}

export function Stat({
  label,
  value,
  icon
}) {
  return (
    <div className="stat">
      <div className="staticon">
        {icon}
      </div>

      <span>{label}</span>

      <b>{value}</b>
    </div>
  );
}

export function OwnerPlace({
  p,
  manage,
  onEdit,
  onViewDetails
}) {
  return (
    <article className="ownerplace">
      <div className="ownerimg">
        {p.photoUrls?.[0] ? (
          <img
            src={resolveImageUrl(p.photoUrls[0])}
            alt=""
          />
        ) : (
          <Building2 />
        )}
      </div>

      <div className="ownerinfo">
        <div className="titleline">
          <h3>{p.name}</h3>

          <span
            className={`status ${p.status.toLowerCase()}`}
          >
            {p.status}
          </span>
        </div>

        <p>
          {p.category} · {p.city} ·
          Adult{' '}
          {money(
            p.adultTicketPrice
          )}
        </p>

        <p className="muted">
          {p.description ||
            'No description added.'}
        </p>
      </div>

      <div
        style={{
          display: 'flex',
          gap: 8,
          alignItems: 'center',
          flexWrap: 'wrap',
          justifyContent: 'flex-end'
        }}
      >
        <button
          className="secondary"
          type="button"
          onClick={onEdit}
        >
          Edit place
        </button>

        <button
          className="secondary"
          disabled={p.status !== 'APPROVED'}
          onClick={manage}
        >
          {p.status === 'APPROVED'
            ? 'Manage slots'
            : 'Awaiting approval'}
        </button>

        {p.status === 'APPROVED' && (
          <button
            className="primary"
            type="button"
            onClick={onViewDetails}
          >
            <BarChart3 size={16} />
            View details
          </button>
        )}
      </div>
    </article>
  );
}


/* =========================
   OWNER PLACE DETAILS
========================= */