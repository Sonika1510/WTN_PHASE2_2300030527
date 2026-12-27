import React from 'react';
import { Link } from 'react-router-dom';
import { students } from '../data/campus.js';

export default function StudentsPage() {
  return <main className="page-content inner-page"><div className="page-intro"><p className="eyebrow"><span /> CAMPUS COMMUNITY</p><h1>People make<br /><em>the place.</em></h1><p>Meet students bringing their own curiosity, perspective, and energy to campus.</p></div><div className="students-toolbar"><span>{students.length} STUDENTS SPOTLIGHTED</span><Link to="/students/dashboard">Open student dashboard <span aria-hidden="true">↗</span></Link></div><div className="student-grid">{students.map((student) => <article className="student-tile" key={student.id}><div className={`student-avatar tone-${student.tone}`}>{student.initials}</div><div className="student-tile-info"><span className="student-id">{student.id}</span><h2>{student.name}</h2><p>{student.department}</p><span className="year-chip">{student.year}</span></div><span className="tile-arrow" aria-hidden="true">↗</span></article>)}</div></main>;
}
