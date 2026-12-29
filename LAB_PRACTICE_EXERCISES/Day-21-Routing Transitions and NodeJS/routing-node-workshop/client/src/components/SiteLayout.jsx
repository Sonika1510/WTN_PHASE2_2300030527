import React from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';

export default function SiteLayout() {
  return <div className="site-shell"><header className="topbar"><Link to="/" className="brand"><span className="brand-mark">P</span><span>campus<span className="brand-light">/paths</span></span></Link><nav className="main-nav" aria-label="Main navigation"><NavLink end to="/">Home</NavLink><NavLink to="/students">Students</NavLink><NavLink to="/courses">Courses</NavLink><NavLink to="/nodejs">Node.js</NavLink><NavLink to="/about">About</NavLink></nav><span className="topbar-chip"><span /> ROUTING WORKSHOP</span></header><Outlet /><footer className="site-footer"><Link to="/" className="footer-brand"><span className="footer-mark">P</span> Campus Paths</Link><span>Nested routes · Dynamic IDs · Node.js <b>·</b> Day 14</span></footer></div>;
}
