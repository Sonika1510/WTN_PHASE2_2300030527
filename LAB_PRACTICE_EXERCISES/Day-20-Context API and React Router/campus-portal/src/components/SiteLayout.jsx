import React from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function SiteLayout() {
  const { user, logout } = useAuth();
  return (
    <div className="site-shell">
      <header className="topbar"><Link className="brand" to="/"><span className="brand-mark">C</span><span>campus<span className="brand-light">/portal</span></span></Link>
        <nav className="main-nav" aria-label="Main navigation"><NavLink end to="/">Home</NavLink><NavLink to="/students">Students</NavLink><NavLink to="/courses">Courses</NavLink><NavLink to="/about">About</NavLink></nav>
        <div className="account-area">{user ? <><Link className="dashboard-shortcut" to="/students/dashboard">Dashboard <span aria-hidden="true">↗</span></Link><button className="account-button" type="button" onClick={logout}><span className="account-avatar">{user.name[0]}</span><span>Sign out</span></button></> : <Link className="sign-in-link" to="/login">Sign in <span aria-hidden="true">↗</span></Link>}</div>
      </header>
      <Outlet />
      <footer className="site-footer"><Link className="footer-brand" to="/"><span className="footer-mark">C</span> Campus Portal</Link><span>Learn together. Grow together. <b>·</b> 2026</span></footer>
    </div>
  );
}
