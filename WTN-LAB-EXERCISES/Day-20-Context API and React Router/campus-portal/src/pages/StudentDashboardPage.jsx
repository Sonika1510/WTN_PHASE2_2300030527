import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { courses, students } from '../data/campus.js';

export default function StudentDashboardPage() {
  const { user } = useAuth();
  return <main className="page-content dashboard-page"><div className="dashboard-welcome"><div><p className="eyebrow"><span /> PERSONAL DASHBOARD</p><h1>Welcome in,<br /><em>{user.name}.</em></h1><p>Your campus snapshot is ready. Here are a few good places to start.</p></div><div className="dashboard-avatar">{user.name.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()}</div></div><div className="dashboard-stats"><div><span>STUDENTS IN THE DIRECTORY</span><strong>0{students.length}</strong><Link to="/students">View community ↗</Link></div><div><span>COURSES TO EXPLORE</span><strong>0{courses.length}</strong><Link to="/courses">Browse courses ↗</Link></div><div><span>ACCOUNT STATUS</span><strong className="status-active">Active</strong><small>Signed in as {user.email}</small></div></div><section className="dashboard-note"><span className="dashboard-note-icon">✳</span><div><span className="section-kicker">A NOTE FOR YOUR DAY</span><h2>Small curiosity can lead somewhere big.</h2><p>Pick a subject you have always wondered about. Your next favorite class might be just one click away.</p></div><Link to="/courses">Find a course <span aria-hidden="true">↗</span></Link></section></main>;
}
