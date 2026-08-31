import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';
import { CATEGORIES, money, dateLabel, timeLabel, resolveImageUrl } from '../utils';
import { Loading, Empty } from './Common';
import { Booking } from './Booking';
import { ImageCarousel } from './Media';

export function Home({ nav }) {
  const [places, setPlaces] =
    useState([]);

  const [search, setSearch] =
    useState('');

  const [cat, setCat] =
    useState('ALL');

  const [selected, setSelected] =
    useState(null);

  const [booking, setBooking] =
    useState(null);

  const [loading, setLoading] =
    useState(true);

  const [err, setErr] =
    useState('');

  useEffect(() => {
    api('/api/places')
      .then(data =>
        setPlaces(
          (data || []).filter(
            place =>
              place.status ===
              'APPROVED'
          )
        )
      )
      .catch(error =>
        setErr(error.message)
      )
      .finally(() =>
        setLoading(false)
      );
  }, []);

  const list = useMemo(() => {
    return places.filter(place =>
      `${place.name} ${place.city} ${place.category}`
        .toLowerCase()
        .includes(
          search.toLowerCase()
        ) &&
      (cat === 'ALL' ||
        place.category === cat)
    );
  }, [
    places,
    search,
    cat
  ]);

  return (
    <>
      <section className="hero">
        <div>
          <p className="eyebrow">
            PLAN SOMETHING GOOD
          </p>

          <h1>
            Places worth stepping out for.
          </h1>

          <p>
            Find a place, pick a date and
            slot, then pay. Availability
            comes directly from Inventory
            Service.
          </p>
        </div>

        <div className="heroCard">
          <Ticket size={30} />

          <span>
            LIVE AVAILABILITY
          </span>

          <strong>
            Book in real time
          </strong>
        </div>
      </section>

      <div className="searchrow">
        <div className="searchbox">
          <Search size={20} />

          <input
            placeholder="Search museums, zoos, forts…"
            value={search}
            onChange={event =>
              setSearch(
                event.target.value
              )
            }
          />
        </div>

        <button className="location">
          <MapPin size={19} />
        </button>
      </div>

      <div className="chips">
        {CATEGORIES.map(category => (
          <button
            key={category}
            className={
              cat === category
                ? 'chip chosen'
                : 'chip'
            }
            onClick={() =>
              setCat(category)
            }
          >
            {category === 'ALL'
              ? 'All'
              : category[0] +
                category
                  .slice(1)
                  .toLowerCase() +
                's'}
          </button>
        ))}
      </div>

      <div className="sectionhead">
        <div>
          <p className="eyebrow">
            EXPLORE
          </p>

          <h2>
            Popular near you
          </h2>
        </div>

        <span>
          {list.length} places
        </span>
      </div>

      {err && (
        <div className="error">
          {err}
        </div>
      )}

      {loading ? (
        <Loading />
      ) : list.length ? (
        <div className="cards">
          {list.map(place => (
            <PlaceCard
              key={place.placeId}
              place={place}
              onClick={() =>
                setSelected(place)
              }
            />
          ))}
        </div>
      ) : (
        <Empty
          title="No approved places yet"
          text="An owner can submit a place and an admin can approve it."
        />
      )}

      {selected && (
        <PlaceDetails
          place={selected}
          close={() =>
            setSelected(null)
          }
          book={() => {
            setBooking(selected);
            setSelected(null);
          }}
        />
      )}

      {booking && (
        <Booking
          place={booking}
          close={() =>
            setBooking(null)
          }
          done={() => {
            setBooking(null);
            nav('bookings');
          }}
        />
      )}
    </>
  );
}

export function PlaceDetails({
  place,
  close,
  book
}) {
  return (
    <div className="backdrop">
      <div className="bookingmodal">
        <div className="modaltop">
          <div>
            <p className="eyebrow">
              {place.category} · {place.city}
            </p>

            <h2>{place.name}</h2>
          </div>

          <button
            className="iconbtn"
            onClick={close}
          >
            <X />
          </button>
        </div>

        <ImageCarousel images={place.photoUrls || []} />

        <div className="bookbody">
          <div className="bookmeta">
            <span>
              <MapPin />
              {place.address ? `${place.address}, ` : ''}
              {place.city}
            </span>

            <span>
              <IndianRupee />
              From {money(place.adultTicketPrice)}
            </span>
          </div>

          <h3>About this place</h3>

          <p className="muted">
            {place.description ||
              'No description provided.'}
          </p>

          <button
            className="primary full"
            onClick={book}
          >
            Continue to booking
            <ArrowRight size={17} />
          </button>
        </div>
      </div>
    </div>
  );
}

export function PlaceCard({
  place,
  onClick
}) {
  return (
    <button
      className="placecard"
      onClick={onClick}
    >
      <div className="placeimg">
        {place.photoUrls?.[0] ? (
          <img
            src={resolveImageUrl(place.photoUrls[0])}
            alt=""
          />
        ) : (
          <Building2 size={34} />
        )}

        <span className="heart">
          <Heart size={18} />
        </span>
      </div>

      <div className="placebody">
        <div className="titleline">
          <h3>{place.name}</h3>

          <span>
            {place.category}
          </span>
        </div>

        <p>
          <MapPin size={14} />

          {place.city}
        </p>

        <strong>
          From{' '}
          {money(
            place.adultTicketPrice
          )}
        </strong>
      </div>
    </button>
  );
}

