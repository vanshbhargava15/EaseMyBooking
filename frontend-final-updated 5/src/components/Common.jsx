import React from 'react';
import { X } from 'lucide-react';
import { Ticket } from 'lucide-react';

export function Modal({ children, className = '' }) {
  return <div className="backdrop"><div className={`formmodal ${className}`}>{children}</div></div>;
}
export function Loading() {
  return <div className="loading" aria-label="Loading"><i /><i /><i /></div>;
}
export function Empty({ title, text }) {
  return <div className="empty"><Ticket /><h3>{title}</h3><p>{text}</p></div>;
}
