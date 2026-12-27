import React from 'react';

export default function StudentCard({ student, featured = false }) {
  return (
    <article className={`student-card${featured ? ' student-card-featured' : ''}`}>
      {featured && <span className="component-tag card-tag">StudentCard</span>}
      <div className={`student-avatar avatar-${student.color}`} aria-hidden="true">{student.initials}</div>
      <div className="card-copy">
        <div className="card-heading">
          <h3>{student.name}</h3>
          <span className="status"><span />{student.status}</span>
        </div>
        <p className="student-email">{student.email}</p>
        <div className="card-meta"><span>{student.course}</span><span className="meta-separator">/</span><span>{student.year}</span></div>
      </div>
      <span className="card-arrow" aria-hidden="true">↗</span>
    </article>
  );
}
