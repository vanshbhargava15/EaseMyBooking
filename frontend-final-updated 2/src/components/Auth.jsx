import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';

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

    // Added for ADMIN creation
    adminCreationPassword: ''
  });

  const [err, setErr] = useState('');
  const [loading, setLoading] =
    useState(false);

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
      setErr(error.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth">
      <div className="authart">
        <div className="authshade">
          <div className="brand light">
            <span className="brandmark">
              <Ticket size={18} />
            </span>

            Ease<span>My</span>Booking
          </div>

          <div>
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
          </div>
        </div>
      </div>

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

            {/* =========================
                REGISTER FIELDS
            ========================= */}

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

                {/* ROLE SELECTION */}

                <Field label="Account type">
                  <select
                    value={f.userRole}
                    onChange={event =>
                      setF({
                        ...f,

                        userRole:
                          event.target.value,

                        // Clear password when
                        // switching role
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

                {/* =========================
                    ONLY SHOW FOR ADMIN
                ========================= */}

                {f.userRole === 'ADMIN' && (
                  <Field label="Admin Creation Password">
                    <input
                      required
                      type="password"
                      placeholder="Enter admin creation password"
                      value={
                        f.adminCreationPassword
                      }
                      onChange={event =>
                        setF({
                          ...f,

                          adminCreationPassword:
                            event.target.value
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

            {err && (
              <div className="error">
                {err}
              </div>
            )}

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

          <button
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
      <span>{label}</span>
      {children}
    </label>
  );
}

/* =========================
   HOME
========================= */
