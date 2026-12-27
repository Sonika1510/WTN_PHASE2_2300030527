import React, { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function LoginPage() {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { isAuthenticated, login } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const destination = location.state?.from?.pathname || '/students/dashboard';

  if (isAuthenticated) return <Navigate to={destination} replace />;

  function submit(event) {
    event.preventDefault();
    if (!name.trim() || !email.trim() || !password.trim()) {
      setError('Please complete all three fields to continue.');
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email.trim())) {
      setError('Enter a valid email address.');
      return;
    }
    login({ name, email });
    navigate(destination, { replace: true });
  }

  return <main className="page-content login-page"><section className="login-card"><div className="login-side"><span className="login-side-kicker">YOUR CAMPUS SPACE</span><div className="login-orbit"><span>C</span><i /><b /></div><h2>Good to have<br />you here.</h2><p>Sign in to open your personal student dashboard.</p><div className="login-side-foot"><span className="online-dot" /> Demo sign-in for this learning project</div></div><div className="login-form-side"><span className="section-kicker">STUDENT ACCOUNT</span><h1>Welcome back.</h1><p className="login-intro">Enter your details to continue to your dashboard.</p><form onSubmit={submit} noValidate><label className="login-label" htmlFor="login-name">Your name</label><input id="login-name" className="login-input" value={name} onChange={(event) => setName(event.target.value)} placeholder="e.g. Maya Iyer" autoComplete="name" /><label className="login-label" htmlFor="login-email">Email address</label><input id="login-email" className="login-input" type="email" value={email} onChange={(event) => setEmail(event.target.value)} placeholder="you@example.edu" autoComplete="email" /><label className="login-label" htmlFor="login-password">Password</label><input id="login-password" className="login-input" type="password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Any value for this demo" autoComplete="current-password" />{error && <p className="login-error" role="alert">{error}</p>}<button className="login-submit" type="submit">Sign in to campus <span aria-hidden="true">↗</span></button></form><p className="login-back"><Link to="/">← Back to home</Link><span>Demo only · no account is created</span></p></div></section></main>;
}
