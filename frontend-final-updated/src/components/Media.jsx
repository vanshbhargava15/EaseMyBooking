import React, { useEffect, useMemo, useState } from 'react';
import { ArrowRight, BarChart3, Building2, CalendarDays, Check, ChevronLeft, ChevronRight, CircleCheck, CircleX, Clock3, CreditCard, Heart, IndianRupee, LogOut, MapPin, Minus, Plus, Search, ShieldCheck, Star, Ticket, Upload, Users, WalletCards, X } from 'lucide-react';
import { resolveImageUrl } from '../utils';

export function ImageCarousel({ images = [] }) {
  const [index, setIndex] = useState(0);

  if (!images.length) {
    return (
      <div className="cover">
        <Building2 size={42} />
      </div>
    );
  }

  const prev = event => {
    event.stopPropagation();
    setIndex(current =>
      current === 0 ? images.length - 1 : current - 1
    );
  };

  const next = event => {
    event.stopPropagation();
    setIndex(current =>
      current === images.length - 1 ? 0 : current + 1
    );
  };

  return (
    <div className="cover carousel">
      <div
        className="carouseltrack"
        style={{
          transform: `translateX(-${index * 100}%)`
        }}
      >
        {images.map((url, i) => (
          <img key={i} src={resolveImageUrl(url)} alt="" />
        ))}
      </div>

      {images.length > 1 && (
        <>
          <button
            type="button"
            className="carouselarrow left"
            aria-label="Previous photo"
            onClick={prev}
          >
            <ChevronLeft size={20} />
          </button>

          <button
            type="button"
            className="carouselarrow right"
            aria-label="Next photo"
            onClick={next}
          >
            <ChevronRight size={20} />
          </button>

          <div className="carouseldots">
            {images.map((_, i) => (
              <span
                key={i}
                className={
                  i === index ? 'dot active' : 'dot'
                }
                onClick={event => {
                  event.stopPropagation();
                  setIndex(i);
                }}
              />
            ))}
          </div>
        </>
      )}
    </div>
  );
}

/* =========================
   BOOKING
========================= */
