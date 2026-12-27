import React from 'react';
import { NavLink, Outlet } from 'react-router-dom';

export default function StudentDirectoryLayout() {
  return <main className="page-content inner-page"><div className="page-intro"><p className="eyebrow"><span /> NESTED ROUTE <span className="eyebrow-divider">/</span> STUDENTS</p><h1>Meet the<br /><em>community.</em></h1><p>Choose a student to open a detail page. Each profile has its own route based on its student ID.</p></div><nav className="student-subnav" aria-label="Student pages"><NavLink end to="/students">Directory overview</NavLink><span>→</span><span className="subnav-current">Student profiles</span></nav><Outlet /></main>;
}
