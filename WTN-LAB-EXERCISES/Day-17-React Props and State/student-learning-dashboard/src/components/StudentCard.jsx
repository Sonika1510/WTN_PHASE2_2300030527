import React from 'react';

export default function StudentCard({ studentId, studentName, department, marks, tone = 'sage', compact = false }) {
  const initials = studentName.split(' ').map((part) => part[0]).slice(0, 2).join('').toUpperCase();

  return (
    <article className={`student-card${compact ? ' student-card-compact' : ''}`}>
      <div className={`student-avatar tone-${tone}`} aria-hidden="true">{initials}</div>
      <div className="student-card-copy">
        <div className="student-card-title"><h3>{studentName}</h3><span className="student-id">{studentId}</span></div>
        <p>{department}</p>
      </div>
      <div className="mark-value"><strong>{marks}</strong><span>marks</span></div>
    </article>
  );
}
