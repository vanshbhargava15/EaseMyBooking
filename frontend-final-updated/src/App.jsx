import React, { useState } from 'react';
import './styles.css';
import { getUser, saveAuth } from './utils';
import { Header } from './components/Header';
import { Auth } from './components/Auth';
import { Home } from './components/Home';
import { Bookings } from './components/Bookings';
import { Waitlist } from './components/Waitlist';
import { Owner } from './components/Owner';
import { Admin } from './components/Admin';
import { Profile } from './components/Profile';

export default function App() {
  const [user, setUser] = useState(getUser());
  const [view, setView] = useState(
    user?.userRole === 'OWNER' ? 'owner' :
    user?.userRole === 'ADMIN' ? 'admin' : 'home'
  );
  const [authMode, setAuthMode] = useState('login');

  const logout = () => {
    sessionStorage.clear();
    setUser(null);
    setView('home');
  };

  const nav = value => {
    setView(value);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  if (!user) {
    return <Auth mode={authMode} setMode={setAuthMode} onAuth={auth => {
      saveAuth(auth);
      setUser(auth.user);
      setView(auth.user.userRole === 'OWNER' ? 'owner' : auth.user.userRole === 'ADMIN' ? 'admin' : 'home');
    }} />;
  }

  return (
    <div className="app">
      <Header user={user} view={view} nav={nav} logout={logout} />
      <main className="page">
        {view === 'home' && <Home nav={nav} />}
        {view === 'bookings' && <Bookings />}
        {view === 'waitlist' && <Waitlist />}
        {view === 'owner' && <Owner user={user} />}
        {view === 'admin' && <Admin />}
        {view === 'profile' && <Profile user={user} logout={logout} />}
      </main>
    </div>
  );
}
