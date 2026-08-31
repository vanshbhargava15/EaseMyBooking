// import React, { useEffect, useMemo, useState } from 'react';
// import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
// import { api } from '../api';

import React, { useEffect, useMemo, useState } from 'react';

import {
  ArrowRight,
  BarChart3,
  Building2,
  CalendarDays,
  Check,
  ChevronLeft,
  ChevronRight,
  CircleCheck,
  CircleX,
  Clock3,
  CreditCard,
  Heart,
  IndianRupee,
  LogOut,
  MapPin,
  Minus,
  Plus,
  Search,
  ShieldCheck,
  Star,
  Ticket,
  Upload,
  Users,
  WalletCards,
  X
} from 'lucide-react';

import { api } from '../api';
import { resolveImageUrl } from '../utils';


export function Auth({
  mode,
  setMode,
  onAuth
}) {

  const [f, setF] = useState({
    username: '',
    password: '',
    fullName: '',
    email: '',
    phone: '',
    userRole: 'TRAVELLER',
    adminCreationPassword: ''
  });

  const [err, setErr] = useState('');
  const [loading, setLoading] = useState(false);


  /* =========================
     PLACE SLIDESHOW
  ========================= */

  const [slides, setSlides] = useState([]);
  const [slideIndex, setSlideIndex] = useState(0);
  const [slidesLoading, setSlidesLoading] = useState(true);


  useEffect(() => {

    let active = true;

    const loadPlaces = async () => {

      try {

        const data = await api('/api/places');

        if (!active) return;

        const placesWithImages =
          (data || []).filter(
            place =>
              place.photoUrls?.length > 0
          );

        setSlides(placesWithImages);

      } catch (error) {

        /*
          Slideshow failure should NOT
          affect login/register.
        */

        if (active) {
          setSlides([]);
        }

      } finally {

        if (active) {
          setSlidesLoading(false);
        }

      }

    };

    loadPlaces();

    return () => {
      active = false;
    };

  }, []);


  /* =========================
     AUTO CHANGE SLIDE
  ========================= */

  useEffect(() => {

    if (slides.length <= 1) return;

    const interval = setInterval(() => {

      setSlideIndex(current =>
        current === slides.length - 1
          ? 0
          : current + 1
      );

    }, 5000);

    return () =>
      clearInterval(interval);

  }, [slides.length]);


  /* =========================
     KEEP INDEX VALID
  ========================= */

  useEffect(() => {

    if (
      slides.length > 0 &&
      slideIndex >= slides.length
    ) {
      setSlideIndex(0);
    }

  }, [
    slides.length,
    slideIndex
  ]);


  /* =========================
     LOGIN / REGISTER
  ========================= */

  const submit = async event => {

    event.preventDefault();

    setErr('');
    setLoading(true);

    try {

      const response = await api(
        mode === 'login'
          ? '/api/auth/login'
          : '/api/auth/register',
        {
          method: 'POST',

          body: JSON.stringify(
            mode === 'login'
              ? {
                  username: f.username,
                  password: f.password
                }
              : f
          )
        }
      );

      onAuth(response);

    } catch (error) {

      setErr(
        error.message ||
        'Unable to complete the request.'
      );

    } finally {

      setLoading(false);

    }

  };


  const currentSlide =
    slides[slideIndex];


  return (

    <div className="auth">

      {/* =====================================
          PLACE SLIDESHOW SIDE
      ===================================== */}

      <div className="authart">

        {currentSlide?.photoUrls?.[0] ? (

          <img
            key={
              currentSlide.placeId ||
              slideIndex
            }
            className="authslideimage"
            src={resolveImageUrl(
              currentSlide.photoUrls[0]
            )}
            alt={
              currentSlide.name ||
              'Featured place'
            }
          />

        ) : (

          <div className="authfallback">
            <Building2 size={64} />
          </div>

        )}


        {/* OVERLAY */}

        <div className="authshade">

          {/* BRAND */}

          <div className="brand light">

            <span className="brandmark">
              <Ticket size={18} />
            </span>

            Ease<span>My</span>Booking

          </div>


          {/* SLIDE CONTENT */}

          <div className="authslidecontent">

            {slidesLoading ? (

              <>
                <p className="eyebrow">
                  DISCOVER · RESERVE · GO
                </p>

                <h1>
                  Discover your next experience.
                </h1>

                <p>
                  Find places, choose your slot,
                  and book your visit.
                </p>
              </>

            ) : currentSlide ? (

              <>
                <div className="authslidebadge">

                  {currentSlide.category ||
                    'DISCOVER'}

                  {currentSlide.city && (
                    <>
                      <span>•</span>
                      {currentSlide.city}
                    </>
                  )}

                </div>

                <h1>
                  {currentSlide.name}
                </h1>

                <p>
                  {currentSlide.description ||
                    `Discover ${currentSlide.name} and book your visit with ease.`}
                </p>
              </>

            ) : (

              <>
                <p className="eyebrow">
                  DISCOVER · RESERVE · GO
                </p>

                <h1>
                  Your next experience is a few
                  clicks away.
                </h1>

                <p>
                  Real-time slots for museums,
                  zoos, forts and parks.
                </p>
              </>

            )}

          </div>


          {/* SLIDE DOTS */}

          {slides.length > 1 && (

            <div className="authslidedots">

              {slides.map(
                (place, index) => (

                  <button
                    key={
                      place.placeId ||
                      index
                    }
                    type="button"
                    className={
                      index === slideIndex
                        ? 'authdot active'
                        : 'authdot'
                    }
                    onClick={() =>
                      setSlideIndex(index)
                    }
                    aria-label={
                      `View ${
                        place.name ||
                        `slide ${index + 1}`
                      }`
                    }
                  />

                )
              )}

            </div>

          )}

        </div>

      </div>


      {/* =====================================
          LOGIN / REGISTER FORM
      ===================================== */}

      <div className="authform">

        <div className="authinner">

          <p className="eyebrow">
            WELCOME
          </p>

          <h2>
            {mode === 'login'
              ? 'Sign in to continue'
              : 'Create your account'}
          </h2>

          <p className="muted">
            {mode === 'login'
              ? 'Use your EaseMyBooking account.'
              : 'Choose a role and start exploring.'}
          </p>


          <form onSubmit={submit}>

            {/* REGISTER FIELDS */}

            {mode === 'register' && (

              <>

                <Field label="Full name">

                  <input
                    required
                    value={f.fullName}
                    onChange={event =>
                      setF({
                        ...f,
                        fullName:
                          event.target.value
                      })
                    }
                  />

                </Field>


                <Field label="Email">

                  <input
                    required
                    type="email"
                    value={f.email}
                    onChange={event =>
                      setF({
                        ...f,
                        email:
                          event.target.value
                      })
                    }
                  />

                </Field>


                <Field label="Phone">

                  <input
                    value={f.phone}
                    onChange={event =>
                      setF({
                        ...f,
                        phone:
                          event.target.value
                      })
                    }
                  />

                </Field>


                <Field label="Account type">

                  <select
                    value={f.userRole}
                    onChange={event =>
                      setF({
                        ...f,

                        userRole:
                          event.target.value,

                        adminCreationPassword:
                          ''
                      })
                    }
                  >

                    <option value="TRAVELLER">
                      TRAVELLER
                    </option>

                    <option value="OWNER">
                      OWNER
                    </option>

                    <option value="ADMIN">
                      ADMIN
                    </option>

                  </select>

                </Field>
                {f.userRole === 'ADMIN' && (
                  <Field label="Admin Super Key">
                    <input
                      required
                      type="password"
                      placeholder="Enter admin super key"
                      value={f.adminCreationPassword}
                      onChange={event =>
                        setF({
                          ...f,
                          adminCreationPassword: event.target.value
                        })
                      }
                    />
                  </Field>
                )}

              </>

            )}


            {/* USERNAME */}

            <Field label="Username">

              <input
                required
                value={f.username}
                onChange={event =>
                  setF({
                    ...f,
                    username:
                      event.target.value
                  })
                }
              />

            </Field>


            {/* PASSWORD */}

            <Field label="Password">

              <input
                required
                minLength="8"
                type="password"
                value={f.password}
                onChange={event =>
                  setF({
                    ...f,
                    password:
                      event.target.value
                  })
                }
              />

            </Field>


            {/* ERROR */}

            {err && (
              <div className="error">
                {err}
              </div>
            )}


            {/* SUBMIT */}

            <button
              className="primary full"
              disabled={loading}
            >
              {loading
                ? 'Please wait…'
                : mode === 'login'
                  ? 'Sign in'
                  : 'Create account'}
            </button>

          </form>


          {/* SWITCH LOGIN / REGISTER */}

          <button
            type="button"
            className="linkbtn"
            onClick={() =>
              setMode(
                mode === 'login'
                  ? 'register'
                  : 'login'
              )
            }
          >

            {mode === 'login'
              ? 'New here? Create an account'
              : 'Already have an account? Sign in'}

          </button>

        </div>

      </div>

    </div>
  );
}


/* =========================
   REUSABLE FIELD
========================= */

export function Field({
  label,
  children
}) {

  return (
    <label className="field">

      <span>
        {label}
      </span>

      {children}

    </label>
  );
}


