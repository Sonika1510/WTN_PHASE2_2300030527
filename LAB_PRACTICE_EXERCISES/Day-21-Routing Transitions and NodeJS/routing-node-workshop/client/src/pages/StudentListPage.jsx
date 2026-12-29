import React from 'react';
import { Link } from 'react-router-dom';
import { students } from '../data/students.js';

export default function StudentListPage() {
  return <section className="student-directory"><div className="directory-heading"><span>STUDENT DIRECTORY</span><span>{students.length} PROFILES</span></div><div className="student-grid">{students.map((student) => <Link className="student-tile" to={`/students/${student.id}`} key={student.id}><span className={`student-avatar tone-${student.tone}`}>{student.initials}</span><span className="student-info"><small>{student.id}</small><strong>{student.name}</strong><span>{student.department}</span><i>{student.year}</i></span><span className="tile-arrow">↗</span></Link>)}</div></section>;
}
