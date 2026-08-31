import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';


export function Profile({
  user,
  logout
}) {
  return (
    <div className="profile">
      <div className="profileavatar">
        {user.fullName?.[0]}
      </div>

      <p className="eyebrow">
        ACCOUNT
      </p>

      <h1>
        {user.fullName}
      </h1>

      <p className="muted">
        {user.email}
      </p>

      <div className="profilegrid">
        <div>
          <span>
            Username
          </span>

          <b>
            {user.username}
          </b>
        </div>

        <div>
          <span>
            Role
          </span>

          <b>
            {user.userRole}
          </b>
        </div>

        <div>
          <span>
            Phone
          </span>

          <b>
            {user.phone ||
              'Not provided'}
          </b>
        </div>
      </div>

      <button
        className="secondary"
        onClick={logout}
      >
        <LogOut size={17} />
        Sign out
      </button>
    </div>
  );
}

/* =========================
   COMMON COMPONENTS
========================= */
