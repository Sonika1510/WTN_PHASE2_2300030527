import React from 'react';

export default function Welcome({ student }) {
  return (
    <section className="welcome-card" aria-labelledby="welcome-title">
      <div className="card-accent" aria-hidden="true" />
      <p className="eyebrow">Student profile · {student.year}</p>
      <h1 id="welcome-title">Welcome, {student.name}!</h1>
      <p className="intro">Your learning journey starts with a component.</p>
      <dl className="student-details">
        <div>
          <dt>Course</dt>
          <dd>{student.course}</dd>
        </div>
        <div>
          <dt>Institution</dt>
          <dd>{student.institution}</dd>
        </div>
      </dl>
      <p className="footer-note">Built with React and Vite</p>
    </section>
  );
}
