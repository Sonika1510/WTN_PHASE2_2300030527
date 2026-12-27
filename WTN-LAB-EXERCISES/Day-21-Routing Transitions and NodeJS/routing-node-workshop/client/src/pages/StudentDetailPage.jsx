import React from 'react';
import { Link, useParams } from 'react-router-dom';
import { students } from '../data/students.js';

export default function StudentDetailPage() {
  const { studentId } = useParams();
  const student = students.find((record) => record.id.toLowerCase() === studentId.toLowerCase());

  if (!student) return <section className="not-found-card"><span className="not-found-icon">?</span><span className="section-kicker">STUDENT NOT FOUND</span><h2>No profile for {studentId}</h2><p>Check the student ID or return to the directory.</p><Link className="primary-link" to="/students">Back to students ↗</Link></section>;

  return <article className="student-detail-card"><Link className="back-link" to="/students">← All students</Link><div className={`detail-avatar tone-${student.tone}`}>{student.initials}</div><span className="detail-route">/students/<strong>{student.id}</strong></span><h2>{student.name}</h2><p className="detail-department">{student.department} <span>·</span> {student.year}</p><p className="detail-about">{student.about}</p><dl className="detail-facts"><div><dt>Student ID</dt><dd>{student.id}</dd></div><div><dt>Campus email</dt><dd>{student.email}</dd></div></dl></article>;
}
