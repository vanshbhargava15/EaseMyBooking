import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { api } from '../api';

export function Header({
  user,
  view,
  nav,
  logout
}) {
  const traveller =
    user.userRole === 'TRAVELLER';

  return (
    <header className="topbar">
      <button
        className="brand"
        onClick={() =>
          nav(
            traveller
              ? 'home'
              : user.userRole === 'OWNER'
                ? 'owner'
                : 'admin'
          )
        }
      >
        <span className="brandmark">
          <Ticket size={18} />
        </span>

        Ease<span>My</span>Booking
      </button>

      <nav>
        {traveller && (
          <>
            <button
              className={
                view === 'home'
                  ? 'navactive'
                  : ''
              }
              onClick={() => nav('home')}
            >
              Explore
            </button>

            <button
              className={
                view === 'bookings'
                  ? 'navactive'
                  : ''
              }
              onClick={() =>
                nav('bookings')
              }
            >
              My bookings
            </button>

            <button
              className={
                view === 'waitlist'
                  ? 'navactive'
                  : ''
              }
              onClick={() => nav('waitlist')}
            >
              My waitlist
            </button>
          </>
        )}

        {user.userRole === 'OWNER' && (
          <button
            className={
              view === 'owner'
                ? 'navactive'
                : ''
            }
            onClick={() => nav('owner')}
          >
            Owner dashboard
          </button>
        )}

        {user.userRole === 'ADMIN' && (
          <button
            className={
              view === 'admin'
                ? 'navactive'
                : ''
            }
            onClick={() => nav('admin')}
          >
            Admin approvals
          </button>
        )}
      </nav>

      <div className="headright">
        <span className="role">
          {user.userRole}
        </span>

        <button
          className="avatar"
          onClick={() => nav('profile')}
        >
          {user.fullName?.[0] || 'U'}
        </button>

        <button
          className="iconbtn"
          onClick={logout}
        >
          <LogOut size={17} />
        </button>
      </div>
    </header>
  );
}

/* =========================
   AUTH
========================= */
